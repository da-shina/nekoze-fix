import yaml, re, sys

file_path = "/Users/cabos/GitHub/nekoze-fix/aidlc/spaces/default/intents/261214-ios-android-port/inception/domain-design/components.md"

with open(file_path) as f:
    content = f.read()

# Extract the fenced yaml block
match = re.search(r'```yaml\n(.*?)\n```', content, re.DOTALL)
if not match:
    print("FAIL: No fenced yaml block found")
    sys.exit(1)

yaml_block = match.group(1)
data = yaml.safe_load(yaml_block)

components = data.get("components", [])
errors = []
warnings = []

# Rule 1: unique component names
names = [c["name"] for c in components]
if len(names) != len(set(names)):
    dupes = [n for n in names if names.count(n) > 1]
    errors.append(f"Duplicate component names: {set(dupes)}")
else:
    print(f"OK: {len(components)} components, all unique names")

declared = set(names)

# Rule 2: every component:/owned_by named is a declared component
for c in components:
    for dep in c.get("depends_on", []):
        dep_name = dep.get("component", "")
        if dep_name not in declared:
            errors.append(f"{c['name']} depends_on '{dep_name}' which is not a declared component")
    for dep in c.get("dependents", []):
        dep_name = dep.get("component", "")
        if dep_name not in declared:
            errors.append(f"{c['name']} has dependent '{dep_name}' which is not a declared component")
    for ent in c.get("entities", []):
        for ref in ent.get("references", []):
            owned_by = ref.get("owned_by", "")
            if owned_by not in declared:
                errors.append(f"Entity {ent['name']} in {c['name']} references '{owned_by}' which is not a declared component")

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
            depent_names = [d.get("component") for d in target.get("dependents", [])]
            if c["name"] not in depent_names:
                errors.append(f"Asymmetry: {c['name']} depends_on {dep_name} but {dep_name} does not list {c['name']} in dependents")
    for dep in c.get("dependents", []):
        dep_name = dep.get("component")
        target = next((x for x in components if x["name"] == dep_name), None)
        if target:
            dep_names = [d.get("component") for d in target.get("depends_on", [])]
            if c["name"] not in dep_names:
                errors.append(f"Asymmetry: {dep_name} lists {c['name']} in dependents but {c['name']} does not depend_on {dep_name}")

# Rule 5: every entity owned by exactly one component
entity_owners = {}
for c in components:
    for ent in c.get("entities", []):
        if ent["name"] in entity_owners:
            errors.append(f"Entity '{ent['name']}' owned by both {entity_owners[ent['name']]} and {c['name']}")
        entity_owners[ent["name"]] = c["name"]

# Rule 6: every references.entity declared under its owned_by component
for c in components:
    for ent in c.get("entities", []):
        for ref in ent.get("references", []):
            ref_entity = ref.get("entity")
            owned_by = ref.get("owned_by")
            owner_comp = next((x for x in components if x["name"] == owned_by), None)
            if owner_comp:
                ent_names = [e["name"] for e in owner_comp.get("entities", [])]
                if ref_entity not in ent_names:
                    errors.append(f"Reference entity '{ref_entity}' (owned_by={owned_by}) not declared under {owned_by}'s entities")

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
            errors.append(f"Entity {ent['name']} in {c['name']} has no identifier")

# Rule 9: dependency direction UI → Session → Services → Domain → Types
layer_order = {"UI": 0, "Session": 1, "Services": 2, "Domain": 3, "Types": 4}

def layer_of(name):
    if name in ("PostureTypes"): return "Types"
    if name in ("PostureAnalyzer", "CalibrationLogic", "TimedConditionGate"): return "Domain"
    if name in ("CameraSessionManager", "PoseDetector", "MotionService", "DeviceRotationService", "AlertPlayer"): return "Services"
    if name in ("PostureSessionManager", "DimPowerPolicy", "FrameThrottle", "MainHopGate", "ProlongedAbsenceTracker", "SettingsStore"): return "Session"
    if name in ("NekozeFixApp", "RootView", "SplashView", "PermissionView", "CalibrationView", "MonitorView", "CameraPreviewView", "PostureOverlayView"): return "UI"
    return None

for c in components:
    l = layer_of(c["name"])
    if l is None:
        warnings.append(f"Cannot determine layer for {c['name']}")
        continue
    for dep in c.get("depends_on", []):
        dl = layer_of(dep.get("component"))
        if dl is None:
            continue
        if layer_order[dl] <= layer_order[l]:
            errors.append(f"Dependency direction violation: {c['name']} ({l}) depends_on {dep.get('component')} ({dl}) — {dl} is not below {l}")

if errors:
    print("\nERRORS:")
    for e in errors:
        print(f"  - {e}")
    sys.exit(1)
else:
    print("\nALL WELL-FORMEDNESS CHECKS PASSED")

if warnings:
    print("\nWARNINGS:")
    for w in warnings:
        print(f"  - {w}")
