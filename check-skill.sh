#!/bin/bash
# Fails when the consumer skill in skills/komoui drifts from the library:
# a public composable missing from the component index, or an import that names nothing.
set -e
cd "$(dirname "$0")"

python3 -I - <<'PY'
import pathlib, re, sys

source = pathlib.Path("komoui/src/commonMain/kotlin")
skill = pathlib.Path("skills/komoui")
files = {p: p.read_text() for p in source.rglob("*.kt")}

# Top-level only (column 0). Further annotations may sit between @Composable and fun.
composable = re.compile(
    r"^@Composable[ \t]*\n(?:@.*\n)*(?:public )?(?:inline |suspend )*fun\s+"
    r"(?:<[^>]+>\s*)?(?:[\w<>]+\.)?(\w+)\s*\(",
    re.M,
)
public = set()
for path, text in files.items():
    if "components" in path.parts:
        public.update(composable.findall(text))

index = (skill / "SKILL.md").read_text().split("## Component index", 1)[1].split("\n## ", 1)[0]
errors = [f"missing from the component index: {n}" for n in sorted(public) if f"`{n}`" not in index]
if not public:
    errors.append("found no public composables, so the pattern in this script is broken")

def declares(package, name):
    decl = re.compile(
        r"^(?:public )?(?:(?:data|enum|sealed|expect|inline|suspend) )*"
        r"(?:fun|class|object|interface|val|var|typealias)\s+"
        r"(?:<[^>]+>\s*)?(?:[\w<>]+\.)?" + name + r"\b",
        re.M,
    )
    return any(
        re.search(rf"^package {re.escape(package)}$", t, re.M) and decl.search(t)
        for t in files.values()
    )

imports = 0
for doc in skill.rglob("*.md"):
    for full in re.findall(r"^\s*import (com\.komoui\.[\w.]+)", doc.read_text(), re.M):
        imports += 1
        package, name = full.rsplit(".", 1)
        if not declares(package, name):
            errors.append(f"{doc}: nothing in the library is named {full}")

if errors:
    sys.exit("\n".join(errors))
print(f"skill ok: {len(public)} composables indexed, {imports} imports resolve")
PY
