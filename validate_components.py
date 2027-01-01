#!/usr/bin/env python3
"""Validate the components YAML block in a components.md file.

Usage: python3 validate_components.py <path-to-components.md>
"""

import argparse
import re
import sys

import yaml

YAML_BLOCK_RE = re.compile(r"```ya?ml[ \t]*\r?\n(.*?)\r?\n```", re.DOTALL)


def parse_args():
    parser = argparse.ArgumentParser(
        description="Validate the components YAML block in components.md."
    )
    parser.add_argument("path", help="Path to the components.md file to validate")
    return parser.parse_args()


def load_components(path):
    try:
        with open(path, encoding="utf-8") as f:
            content = f.read()
    except OSError as exc:
        raise ValueError(f"Cannot read {path}: {exc}") from exc

    blocks = YAML_BLOCK_RE.findall(content)
    if not blocks:
        raise ValueError("No fenced yaml block found")

    candidates = []
    parse_errors = []
    for index, block in enumerate(blocks, start=1):
        try:
            data = yaml.safe_load(block)
        except yaml.YAMLError as exc:
            parse_errors.append(f"block {index}: {exc}")
            continue
        if isinstance(data, dict) and "components" in data:
            candidates.append((index, data))

    if not candidates:
        detail = f" ({'; '.join(parse_errors)})" if parse_errors else ""
        raise ValueError(f"No fenced yaml block with a 'components' key found{detail}")
    if len(candidates) > 1:
        indexes = ", ".join(str(index) for index, _ in candidates)
        raise ValueError(
            f"Multiple fenced yaml blocks contain a 'components' key (blocks: {indexes})"
        )

    _, data = candidates[0]
    if "components" not in data:
        raise ValueError("Missing required 'components' key")
    components = data["components"]
    if not isinstance(components, list):
        raise ValueError(
            f"Invalid 'components' key: expected a list, got {type(components).__name__}"
        )

    structural_errors = []
    for index, comp in enumerate(components):
        if not isinstance(comp, dict):
            structural_errors.append(f"components[{index}] must be a mapping")
            continue
        name = comp.get("name")
        if not isinstance(name, str) or not name:
            structural_errors.append(
                f"components[{index}] must have a non-empty string 'name'"
            )
        for key in ("depends_on", "dependents"):
            if key in comp:
                if not isinstance(comp[key], list) or not all(
                    isinstance(item, dict) for item in comp[key]
                ):
                    structural_errors.append(
                        f"components[{index}].{key} must be a list of mappings"
                    )
                else:
                    for dep_index, dep in enumerate(comp[key]):
                        dep_component = dep.get("component", "")
                        if not isinstance(dep_component, str) or not dep_component:
                            structural_errors.append(
                                f"components[{index}].{key}[{dep_index}].component must be a non-empty string"
                            )
        if "entities" in comp:
            if not isinstance(comp["entities"], list) or not all(
                isinstance(item, dict) for item in comp["entities"]
            ):
                structural_errors.append(
                    f"components[{index}].entities must be a list of mappings"
                )
            else:
                for entity_index, entity in enumerate(comp["entities"]):
                    if not isinstance(entity.get("name"), str) or not entity["name"]:
                        structural_errors.append(
                            f"components[{index}].entities[{entity_index}] must have a non-empty string 'name'"
                        )
                    if "references" in entity:
                        refs = entity["references"]
                        if not isinstance(refs, list) or not all(
                            isinstance(item, dict) for item in refs
                        ):
                            structural_errors.append(
                                f"components[{index}].entities[{entity_index}].references must be a list of mappings"
                            )
                        else:
                            for ref_index, ref in enumerate(refs):
                                owned_by = ref.get("owned_by", "")
                                if not isinstance(owned_by, str) or not owned_by:
                                    structural_errors.append(
                                        f"components[{index}].entities[{entity_index}].references[{ref_index}].owned_by must be a non-empty string"
                                    )

    if structural_errors:
        raise ValueError("Invalid components structure: " + "; ".join(structural_errors))
    return components


def validate(components):
    errors = []
    warnings = []

    # Rule 1: unique component names
    names = [c["name"] for c in components]
    if len(names) != len(set(names)):
        dupes = sorted({n for n in names if names.count(n) > 1})
        errors.append(f"Duplicate component names: {dupes}")
    else:
        print(f"OK: {len(components)} components, all unique names")

    declared = set(names)

    # Rule 2: every component:/owned_by named is a declared component
    for c in components:
        for dep in c.get("depends_on", []):
            dep_name = dep.get("component", "")
            if dep_name not in declared:
                errors.append(
                    f"{c['name']} depends_on '{dep_name}' which is not a declared component"
                )
        for dep in c.get("dependents", []):
            dep_name = dep.get("component", "")
            if dep_name not in declared:
                errors.append(
                    f"{c['name']} has dependent '{dep_name}' which is not a declared component"
                )
        for ent in c.get("entities", []):
            for ref in ent.get("references", []):
                owned_by = ref.get("owned_by", "")
                if owned_by not in declared:
                    errors.append(
                        f"Entity {ent.get('name', '')} in {c['name']} references '{owned_by}' which is not a declared component"
                    )

    # Rule 3: no self-dependency
    for c in components:
        for dep in c.get("depends_on", []):
            if dep.get("component") == c["name"]:
                errors.append(f"{c['name']} depends on itself")

    # Rule 4: depends_on/dependents symmetric
    for c in components:
        for dep in c.get("depends_on", []):
            dep_name = dep.get("component")
            target = next((x for x in components if x["name"] == dep_name), None)
            if target:
                dependent_names = [d.get("component") for d in target.get("dependents", [])]
                if c["name"] not in dependent_names:
                    errors.append(
                        f"Asymmetry: {c['name']} depends_on {dep_name} but {dep_name} does not list {c['name']} in dependents"
                    )
        for dep in c.get("dependents", []):
            dep_name = dep.get("component")
            target = next((x for x in components if x["name"] == dep_name), None)
            if target:
                depend_names = [d.get("component") for d in target.get("depends_on", [])]
                if c["name"] not in depend_names:
                    errors.append(
                        f"Asymmetry: {c['name']} lists {dep_name} in dependents but {dep_name} does not depend_on {c['name']}"
                    )

    # Rule 5: every entity owned by exactly one component
    entity_owners = {}
    for c in components:
        for ent in c.get("entities", []):
            entity_name = ent.get("name", "")
            if entity_name in entity_owners:
                errors.append(
                    f"Entity '{entity_name}' owned by both {entity_owners[entity_name]} and {c['name']}"
                )
            entity_owners[entity_name] = c["name"]

    # Rule 6: every references.entity declared under its owned_by component
    for c in components:
        for ent in c.get("entities", []):
            for ref in ent.get("references", []):
                ref_entity = ref.get("entity")
                owned_by = ref.get("owned_by")
                owner_comp = next((x for x in components if x["name"] == owned_by), None)
                if owner_comp:
                    ent_names = [e.get("name") for e in owner_comp.get("entities", [])]
                    if ref_entity not in ent_names:
                        errors.append(
                            f"Reference entity '{ref_entity}' (owned_by={owned_by}) not declared under {owned_by}'s entities"
                        )

    # Rule 7: acyclic dependency graph
    adj = {c["name"]: [d.get("component") for d in c.get("depends_on", [])] for c in components}

    def has_cycle():
        WHITE, GRAY, BLACK = 0, 1, 2
        color = {n: WHITE for n in adj}

        def dfs(u):
            color[u] = GRAY
            for v in adj[u]:
                if v not in color:
                    continue
                if color[v] == GRAY:
                    return True
                if color[v] == WHITE and dfs(v):
                    return True
            color[u] = BLACK
            return False

        for n in adj:
            if color[n] == WHITE:
                if dfs(n):
                    return True
        return False

    if has_cycle():
        errors.append("Dependency graph has a cycle")
    else:
        print("OK: dependency graph is acyclic")

    # Rule 8: each entity has an identifier
    for c in components:
        for ent in c.get("entities", []):
            if not ent.get("identifier"):
                errors.append(f"Entity {ent.get('name', '')} in {c['name']} has no identifier")

    # Rule 9: dependency direction UI → Session → Services → Domain → Types
    layer_order = {"UI": 0, "Session": 1, "Services": 2, "Domain": 3, "Types": 4}

    # コンポーネント名 → レイヤー名のマッピング。
    # データソース: aidlc/spaces/default/codekb/NekozeFix-spec/component-inventory.md の5レイヤー定義。
    # Primitive Obsession（ifカスケードによるハードコード）を排除し、
    # コンポーネント追加・変更時は辞書を更新するだけで済むデータ駆動構造にする。
    COMPONENT_LAYER_MAP = {
        # Types (基礎型・プロトコル)
        "PostureTypes": "Types",
        # Domain (ドメインロジック)
        "PostureAnalyzer": "Domain",
        "CalibrationLogic": "Domain",
        "TimedConditionGate": "Domain",
        # Services (外部リソース・デバイス連携)
        "CameraSessionManager": "Services",
        "PoseDetector": "Services",
        "MotionService": "Services",
        "DeviceRotationService": "Services",
        "AlertPlayer": "Services",
        # Session (セッション・設定管理)
        "PostureSessionManager": "Session",
        "DimPowerPolicy": "Session",
        "FrameThrottle": "Session",
        "MainHopGate": "Session",
        "ProlongedAbsenceTracker": "Session",
        "SettingsStore": "Session",
        # UI (ユーザーインターフェース)
        "NekozeFixApp": "UI",
        "RootView": "UI",
        "SplashView": "UI",
        "PermissionView": "UI",
        "CalibrationView": "UI",
        "MonitorView": "UI",
        "CameraPreviewView": "UI",
        "PostureOverlayView": "UI",
    }

    def layer_of(name):
        return COMPONENT_LAYER_MAP.get(name)

    for c in components:
        layer = layer_of(c["name"])
        if layer is None:
            warnings.append(f"Cannot determine layer for {c['name']}")
            continue
        for dep in c.get("depends_on", []):
            dep_layer = layer_of(dep.get("component"))
            if dep_layer is None:
                continue
            if layer_order[dep_layer] < layer_order[layer]:
                errors.append(
                    f"Dependency direction violation: {c['name']} ({layer}) depends_on {dep.get('component')} ({dep_layer}) — {dep_layer} is not below {layer}"
                )

    return errors, warnings


def main():
    args = parse_args()
    try:
        components = load_components(args.path)
    except ValueError as exc:
        print(f"FAIL: {exc}")
        return 1

    errors, warnings = validate(components)

    if errors:
        print("\nERRORS:")
        for error in errors:
            print(f"  - {error}")
        if warnings:
            print("\nWARNINGS:")
            for warning in warnings:
                print(f"  - {warning}")
        return 1

    print("\nALL WELL-FORMEDNESS CHECKS PASSED")
    if warnings:
        print("\nWARNINGS:")
        for warning in warnings:
            print(f"  - {warning}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
