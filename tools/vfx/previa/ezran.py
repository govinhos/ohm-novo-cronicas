"""Refaz as partes do Ezran em ezran.json a partir de EzranMalha.java. Os clipes ficam como estão. uso: python3 tools/vfx/previa/ezran.py"""
import json, pathlib, re
AQUI = pathlib.Path(__file__).resolve().parent
java = (AQUI / "../../../src/main/java/com/ohm/client/render/bb/EzranMalha.java").read_text(encoding="utf-8")
num = lambda s: [float(v.strip().rstrip("fF")) for v in s.split(",")]
partes = []
for var, pai, nome, corpo, pose in re.findall(r'(?:PartDefinition (p\d+) = )?(\w+)\.addOrReplaceChild\("(\w+)", (CubeListBuilder\.create\(\).*?), PartPose\.offset(?:AndRotation)?\(([^)]*)\)\);', java, re.S):
    cubos = [num(a) + num(b) + ([float(d)] if d else []) for a, b, d in re.findall(r'texOffs\(([^)]*)\)\.addBox\(((?:-?[\d.]+f?(?:, )?)+?)(?:, new CubeDeformation\((-?[\d.]+)f?\))?\)', corpo)]
    partes.append({**({"id": var} if var else {}), "parent": pai, "n": nome, "cubes": cubos, "pos": num(pose)})
f = AQUI / "ezran.json"
d = json.loads(f.read_text(encoding="utf-8")); antes = {p["n"] for p in d["partes"]}
assert antes <= {p["n"] for p in partes}, antes - {p["n"] for p in partes}
d["partes"] = partes
f.write_text(json.dumps(d, separators=(",", ":")), encoding="utf-8")
print(len(partes), "partes", sum(len(p["cubes"]) for p in partes), "cubos")
