#!/bin/zsh

# Controller-owned replay. Product behavior is exercised only through public Sarga commands.
setopt no_unset pipe_fail
zmodload zsh/datetime
export LC_ALL=C
export SARGA_BUILD_TRACE=1

readonly script_path=${0:A}
readonly script_dir=${script_path:h}
readonly repo_dir=${script_dir:h}
readonly reports=${SARGA_REPLAY_LOTUS_REPORTS:-"$repo_dir/build/cli-replay"}
readonly workspace_dir=${SARGA_REPLAY_LOTUS_WORKSPACES:-"$repo_dir/build/cli-replay"}
umask 077

stop_children() {
    local worker="$1" child
    for child in ${(f)"$(pgrep -P "$worker" 2>/dev/null)"}; do
        [[ -z "$child" ]] || stop_children "$child"
    done
    kill -TERM "$worker" 2>/dev/null || true
}

skip_active() {
    local requested="${1:-}" expected="${2:-}"
    if [[ -z "$requested" || -z "$expected" ]]; then
        print -u2 'Usage: run-lotus-cli.zsh skip-active <report-directory> <exact command label>'
        return 2
    fi
    local report=${requested:A}
    if [[ "${report:h}" != "${reports:A}" && "${report:h}" != "${reports:A}/java" ]]; then
        print -u2 'Select a report created by this replay script.'
        return 2
    fi
    local state="$report/active-command.tsv" runner worker label began snapshot
    if [[ ! -f "$state" || -L "$state" ]]; then
        print -u2 'This report has no active command registered.'
        return 2
    fi
    snapshot=$(< "$state")
    IFS=$'\t' read -r runner worker label began <<< "$snapshot"
    if [[ "$label" != "$expected" || "$runner" != <-> || "$worker" != <-> ||
          "$began" != <->.<-> || "${label//[^a-zA-Z0-9 -]/}" != "$label" ]]; then
        print -u2 "The active command differs from '$expected'. No process was stopped."
        return 2
    fi
    local parent_process runner_command runner_cwd
    parent_process=$(ps -p "$worker" -o ppid= | tr -d '[:space:]')
    runner_command=$(ps -ww -p "$runner" -o args=)
    if [[ "$runner_command" == '/bin/zsh ./run-lotus-cli.zsh '* ]]; then
        runner_cwd=$(lsof -a -p "$runner" -d cwd -Fn | sed -n 's/^n//p')
        if [[ "$runner_cwd" == "$script_dir" ]]; then runner_command="$script_path"; fi
    fi
    if [[ "$parent_process" != "$runner" || "$runner_command" != *"$script_path"* ||
          ! -f "$state" || "$(< "$state")" != "$snapshot" ]]; then
        print -u2 'The command already changed or ended. No process was stopped.'
        return 2
    fi
    local marker="$report/.skip-$worker-$began"
    printf '%s\t%s\t%s\n' "$(date '+%Y-%m-%dT%H:%M:%S%z')" "$label"         'Operator requested skip. Recorded as failed if interrupted.' > "$marker" || return 1
    stop_children "$worker"
    print -r -- "Skip requested for '$label' (PID $worker)."
}

if [[ "${1:-}" == skip-active ]]; then
    skip_active "${2:-}" "${3:-}"
    exit $?
fi

if [[ "${1:-}" == ide ]]; then
    shift
    if [[ -z "${SARGA_REPLAY_LOTUS_IDE_RUNNER:-}" ]]; then
        print -u2 'Set SARGA_REPLAY_LOTUS_IDE_RUNNER to the shared IDE replay runner.'
        exit 2
    fi
    exec python3 "$SARGA_REPLAY_LOTUS_IDE_RUNNER" "$@"
fi

syntax=kotlin
if [[ "${1:-}" == kotlin || "${1:-}" == java ]]; then
    syntax=$1
    shift
fi
usage() {
    print -u2 'Usage: run-lotus-cli.zsh [kotlin|java] [--print-project|all [--skip-pipelines]|ring|failing|assembly|component <name>]'
}
project_base=${SARGA_REPLAY_LOTUS_PROJECT:-$repo_dir}
if [[ -d "$project_base/$syntax" ]]; then
    project="$project_base/$syntax"
elif [[ -n "${SARGA_REPLAY_LOTUS_PROJECT:-}" ]]; then
    project="$project_base"
else
    project="$repo_dir/$syntax"
fi
readonly project=${project:A}
if [[ "${1:-}" == --print-project ]]; then
    print -r -- "$project"
    exit 0
fi
if [[ "${1:-}" == --help || "${1:-}" == -h ]]; then
    usage
    exit 0
fi
readonly selection=${1:-all}
case "$selection" in
    all|ring|failing|assembly|component) ;;
    *) usage; exit 2 ;;
esac
if [[ "$syntax" == java && ( "$selection" != all || $# -gt 1 ) ]]; then
    print -u2 'The Java starter currently supports its compile replay. Use: run-lotus-cli.zsh java'
    exit 2
fi
if [[ ! -f "$project/sarga.project.json" ||
      ( "$syntax" == kotlin && ! -d "$project/lotus-ring" ) ||
      ( "$syntax" == java && ! -d "$project/src/main/java" ) ]]; then
    print -u2 "Missing $syntax project inputs in $project"
    exit 2
fi
skip_pipelines=false
if [[ "$selection" == all && -n "${2:-}" ]]; then
    if [[ "$2" != --skip-pipelines || $# -ne 2 ]]; then
        print -u2 'Usage: run-lotus-cli.zsh all [--skip-pipelines]'
        exit 2
    fi
    skip_pipelines=true
fi
component=''
if [[ "$selection" == component ]]; then
    component=${2:-}
    case "$component" in
        band|center-diamond|cup-petal|shoulder-petal|cup) ;;
        *) print -u2 'Choose band, center-diamond, cup-petal, shoulder-petal, or cup.'; exit 2 ;;
    esac
fi
readonly project_identity=${SARGA_REPLAY_PROJECT_IDENTITY:-}
readonly sdk_link="$HOME/.local/lib/sarga/current"
readonly sdk_selection=${SARGA_REPLAY_SDK:-$sdk_link}
readonly sdk=${sdk_selection:A}
readonly pinned_launcher="$sdk/bin/sarga"
if [[ -n "${SARGA_REPLAY_SDK:-}" ]]; then
    readonly launcher=${SARGA_REPLAY_LAUNCHER:-$pinned_launcher}
else
    readonly launcher=${SARGA_REPLAY_LAUNCHER:-$HOME/.local/bin/sarga}
fi
readonly launcher_target=${pinned_launcher:A}
readonly timestamp=$(date '+%Y%m%dT%H%M%S%z')
report_home=$reports
if [[ "$syntax" == java ]]; then report_home="$reports/java"; fi
readonly report_dir="$report_home/$timestamp"
readonly timings="$report_dir/timings-$timestamp.tsv"
readonly active_command="$report_dir/active-command.tsv"
readonly assembly_id=lotus-ring-assembly-direct
readonly proof_component=center-diamond
readonly proof_source=src/main/sarga/artwork/lotus/models/diamond/CenterDiamond.sarga
suite_failed=0
readonly warm_from=${SARGA_REPLAY_WARM_FROM:-}
readonly keep_work=${SARGA_REPLAY_KEEP_WORK:-false}
if [[ "$selection" == all && -n "$warm_from" ]]; then
    print -u2 'Full replay measures independent cold and warm pairs. Remove SARGA_REPLAY_WARM_FROM.'
    exit 2
fi
if [[ -n "$warm_from" ]]; then
    warm_report=${warm_from:A}
    if [[ "${warm_report:h}" != "${report_home:A}" || -e "$warm_report/runner.tsv" ||
        ! -f "$warm_report/cache-workspace.tsv" || "$keep_work" == true ]]; then
        print -u2 'Select a finished clean report whose replay workspace was kept.'
        exit 2
    fi
    IFS=$'\t' read -r work prior_sdk prior_syntax < "$warm_report/cache-workspace.tsv"
    if [[ "${work:h}" != "${workspace_dir:A}" || "${work:t}" != .replay.* || ! -d "$work" ||
        -L "$work" || "$prior_sdk" != "$sdk" || "${prior_syntax:-kotlin}" != "$syntax" ||
        ! -d "$work/LotusDiamondRing" ]]; then
        print -u2 'The warm replay workspace or SDK differs from the clean report.'
        exit 2
    fi
else
    mkdir -p "$workspace_dir" || exit 1
    work=$(mktemp -d "$workspace_dir/.replay.XXXXXX") || exit 1
fi
readonly work
readonly project_copy="$work/LotusDiamondRing"
export PATH="${launcher:h}:$PATH"

active_pid=''
track_command() {
    local label="$1" began="$2"
    local temporary="$active_command.$$"
    printf '%s\t%s\t%s\t%.6f\n' "$$" "$active_pid" "$label" "$began" > "$temporary" &&
        mv -- "$temporary" "$active_command"
}

finish_command() {
    local label="$1" began="$2" started_key
    printf -v started_key '%.6f' "$began"
    local marker="$report_dir/.skip-$active_pid-$started_key"
    rm -f -- "$active_command"
    active_pid=''
    [[ -f "$marker" ]] || return 1
    mv -- "$marker" "$report_dir/logs/${label// /-}-manual-skip.txt"
}

cleanup() {
    if [[ -n "$active_pid" ]]; then
        stop_children "$active_pid"
        wait "$active_pid" 2>/dev/null || true
    fi
    rm -f -- "$active_command" "$active_command.$$"
    rm -f -- "$report_dir/runner.tsv"
    if [[ "$keep_work" != true ]] || [[ ! -f "$report_dir/cache-workspace.tsv" ]]; then
        rm -rf -- "$work"
    fi
}
mkdir -p "$report_home" || exit 1
mkdir "$report_dir" && mkdir "$report_dir/logs" || exit 1
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

if [[ ! -x "$launcher" || ! -x "$pinned_launcher" || ! -f "$sdk/local-install.json" || "${launcher:A}" != "$launcher_target" ]]; then
    print -u2 'The selected launcher does not match the selected user SDK receipt.'
    exit 1
fi
{
    printf 'Observed at: %s\nProject: %s\nSyntax: %s\nLauncher: %s\nSDK: %s\n\n' "$timestamp" "$project" "$syntax" "$launcher" "$sdk"
    cat "$sdk/local-install.json"
} > "$report_dir/sdk-receipt.txt"
printf 'command\tseconds\tresult\texit\tcase\targuments\tlog\n' > "$timings"
printf '%s\t%s\n' "$$" "$selection" > "$report_dir/runner.tsv"
if [[ "$syntax" == java ]]; then
    printf 'java-starter-v1\n' > "$report_dir/replay-schema.txt"
else
    printf 'source-plans-v3\n' > "$report_dir/replay-schema.txt"
fi
print -r -- "$timings"

copy_project() {
    local source="$1" destination="$2"
    mkdir -p "$destination/.sarga-local" || return 1
    rsync -a --exclude=.git --exclude=.gradle --exclude=.sarga-local --exclude=build --exclude=.DS_Store --exclude=/test --exclude=/results --exclude=/replay-output --exclude=/lotus-ring/results --exclude=/lotus-ring/replay-output \
        "$source/" "$destination/" || return 1
    if [[ -f "$source/.sarga-local/blender-package.properties" ]]; then
        cp "$source/.sarga-local/blender-package.properties" "$destination/.sarga-local/"
    fi
}

if [[ -z "$warm_from" ]]; then
    copy_project "$project" "$project_copy" || exit 1
    if [[ -n "$project_identity" ]]; then
        [[ -f "$project_identity" ]] || exit 1
        for identity in "$project_copy"/**/sarga.build.json(.N); do
            cp -p "$project_identity" "$identity" || exit 1
        done
    fi
else
    printf 'warm (%s)\n' "${warm_report:t}" > "$report_dir/cache-phase.txt"
fi

replay_phase=''
case_passed=false
case_label() {
    if [[ -n "$replay_phase" ]]; then
        print -r -- "$1 $replay_phase"
    else
        print -r -- "$1"
    fi
}

cache_pair() {
    local command_label="$1" runner="$2" description="$3"
    shift 3
    local replay_phase=cold case_passed=false
    local dir="$(mktemp -d "$work/pair.XXXXXX")" || return 1
    local copy="$dir/LotusDiamondRing"
    copy_project "$project_copy" "$copy" || exit 1
    local cwd="$copy/lotus-ring"
    if [[ "$runner" == run_viewer || "$syntax" == java ]]; then cwd="$copy"; fi
    "$runner" "$command_label" "$cwd" "$description" "$@"
    replay_phase=warm
    if [[ "$case_passed" == true ]]; then
        "$runner" "$command_label" "$cwd" "$description" "$@"
    else
        printf '%s\t\tCOLD FAILED\t\tCold case did not complete\t\t\n' "$(case_label "$command_label")" >> "$timings"
    fi
    rm -rf -- "$dir"
}

require_sdk() {
    if [[ "${sdk_selection:A}" != "$sdk" || ! -x "$launcher" || "${launcher:A}" != "$launcher_target" ]]; then
        print -u2 'The selected user SDK changed or became unavailable. The partial report is retained.'
        exit 2
    fi
}

record() {
    local label="$1" elapsed="$2" outcome="$3" rc="$4" case_name="$5" cwd="$6" log="$7"
    shift 7
    printf '%s\t%.3f\t%s\t%s\t%s\t%s\t%s\n' \
        "$label" "$elapsed" "$outcome" "$rc" "$case_name" \
        "cd ${(q)cwd} && ${(q)launcher} ${(j: :)${(q)@}}" "logs/${log:t}" >> "$timings"
    printf '%-31s %8.3f s  %s\n' "$label" "$elapsed" "$outcome"
    case "$outcome" in
        OK|'HOST READY') case_passed=true ;;
        *) case_passed=false; suite_failed=1 ;;
    esac
}

run_sarga() {
    local command_label="$1" cwd="$2" case_name="$3"
    shift 3
    local label="$(case_label "$command_label")"
    local started finished rc=0 log="$report_dir/logs/${label// /-}.txt"
    local outcome='OK' manually_stopped=false publication=''
    require_sdk
    started=$EPOCHREALTIME
    (cd "$cwd" && exec "$launcher" "$@") > "$log" 2>&1 &
    active_pid=$!
    track_command "$label" "$started" || exit 1
    wait "$active_pid" || rc=$?
    finished=$EPOCHREALTIME
    finish_command "$label" "$started" && manually_stopped=true
    if [[ "$manually_stopped" == true ]] && ((rc != 0)); then
        outcome='FAILED (MANUAL SKIP)'
    elif ((rc==124)); then
        outcome='SDK TIMEOUT'
    elif ((rc!=0)); then
        outcome='FAILED'
    else
        local proof_started=$EPOCHREALTIME
        if ! verify_result "$command_label" "$cwd" "$log"; then outcome='OUTPUT UNVERIFIED'; fi
        case "$command_label" in
            'run plan'|'run -class component'|'run -class assembly'|'run -jar'|'run -pipeline ring'|'run -pipeline studio')
                local proof_finished=$EPOCHREALTIME
                printf 'CLI seconds: %.3f\nReopen and evidence seconds: %.3f\nPublication: %s\n' \
                    "$((finished-started))" "$((proof_finished-proof_started))" "${publication:-unverified}" > "${log%.txt}-phase-times.txt"
                finished=$proof_finished ;;
        esac
    fi
    if [[ "$outcome" != OK ]]; then
        retain_failure "$cwd" "$log"
    fi
    if [[ -n "$publication" && "$outcome" == OK ]]; then case_name+=" · $publication generation"; fi
    record "$label" "$((finished-started))" "$outcome" "$rc" "$case_name" "$cwd" "$log" "$@"
    require_sdk
}

retain_failure() {
    local cwd="$1" log="$2" operation detail
    operation=$(sed -nE 's/^Sarga: .*diagnostics: (.*)\.$/\1/p' "$log" | tail -n 1)
    if [[ -z "$operation" ]]; then
        operation=$(find "$cwd/.sarga-local/operations" -mindepth 1 -maxdepth 1 -type d -newer "$log" -print 2>/dev/null | head -n 1)
    fi
    if [[ "$operation" == "$cwd/.sarga-local/operations/"* && -d "$operation" && ! -L "$operation" ]]; then
        for detail in native-failure.json execution-worker-exception.txt execution-service-exception.txt; do
            if [[ -f "$operation/$detail" && ! -L "$operation/$detail" ]]; then
                cp -p "$operation/$detail" "${log%.txt}-$detail"
            fi
        done
    fi
}

operation_class() {
    jq -er --arg target "$2" '.operations[] | select(.declaration.task.localId == $target).class' "$1/sarga.run.json"
}

verify_blend_file() {
    local result="$1" cwd="$2" log="$3" expected="${4:-mesh}"
    [[ -s "$result" && ! -L "$result" && "$result" == "$cwd/"* ]] || return 1
    local blender_root blender reopen_code evidence file_id
    blender_root=$(sed -n 's/^root=//p' "$cwd/blender-package.local.properties") || return 1
    blender="$blender_root/Contents/MacOS/Blender"
    if [[ ! -x "$blender" ]]; then blender="$blender_root/Contents/MacOS/blender"; fi
    [[ "$blender_root" == /* && -x "$blender" ]] || return 1
    reopen_code=$(cat <<'PYBLENDER'
import bpy, json, sys
from pathlib import Path
path, expected = sys.argv[sys.argv.index("--") + 1:]
path = Path(path).resolve(strict=True)
bpy.ops.wm.open_mainfile(filepath=str(path), load_ui=False)
scene = bpy.context.scene
assert scene is not None
objects = tuple(scene.objects)
if expected == "mesh":
    assert any(obj.type == "MESH" and len(obj.data.vertices) and len(obj.data.polygons) for obj in objects), "Expected saved mesh geometry"
elif expected == "world":
    assert scene.world is not None, "Expected a saved World"
else:
    assert any(obj.type == expected for obj in objects), f"Expected a saved {expected}"
print("REOPEN " + json.dumps({"artifact": str(path), "objects": len(objects), "expected": expected}), flush=True)
PYBLENDER
    )
    file_id="${result:t:r}"
    "$blender" --background --factory-startup --python-exit-code 6 --python-expr "$reopen_code" -- "$result" "$expected" \
        > "${log%.txt}-$file_id-reopen.txt" 2>&1 || return 1
    grep -q '^REOPEN ' "${log%.txt}-$file_id-reopen.txt" || return 1
    evidence="$report_dir/accepted/${${log:t}%.txt}"
    mkdir -p "$evidence" || return 1
    cp -p "$result" "$evidence/$file_id.blend" || return 1
    shasum -a 256 "$evidence/$file_id.blend" >> "${log%.txt}-blend.txt"
}

verify_run() {
    local label="$1" cwd="$2" log="$3" result target
    local launches=$(grep -c $'^SARGA_BUILD_SPAN\tcli.run.compiled-native\t' "$log" || true)
    local hits=$(grep -c $'^SARGA_BUILD_SPAN\tcli.run.compiled-output-hit\t' "$log" || true)
    if (( launches > 0 && hits > 0 )); then publication=mixed
    elif (( launches > 0 )); then publication=fresh
    elif (( hits > 0 )); then publication=reused
    else return 1
    fi
    if [[ "$replay_phase" == cold && "$publication" != fresh ]]; then return 1; fi
    case "$label" in
        'run -pipeline ring') verify_blend_file "$cwd/build/results/assets/lotus-ring.blend" "$cwd" "$log" ;;
        'run -pipeline studio')
            local asset expected
            for asset in cup-petal-json cup-petal-yaml product-lighting photoshoot-lighting product-camera photoshoot-cameras studio-world jewelry-presentation; do
                case "$asset" in
                    *lighting) expected=LIGHT ;;
                    *camera|*cameras) expected=CAMERA ;;
                    *world) expected=world ;;
                    *) expected=mesh ;;
                esac
                verify_blend_file "$cwd/build/results/studio/$asset.blend" "$cwd" "$log" "$expected" || return 1
            done ;;
        'run -class assembly'|'run -class component'|'run -jar'|'run plan')
            case "$label" in
                'run -class assembly') target=$assembly_id ;;
                'run -class component') target=${component:-$proof_component} ;;
                *) target=$proof_component ;;
            esac
            result=$(awk -v prefix="$cwd/build/sarga/runs/$target/" 'index($0,prefix)==1 && /\/final[.]blend$/ { print }' "$log" | tail -1)
            verify_blend_file "$result" "$cwd" "$log" ;;
    esac
}

verify_result() {
    local label="$1" cwd="$2" log="$3"
    case "$label" in
        init) [[ -s "$starter/sarga.build.json" ]] ;;
        'compile Java starter') [[ -s "$cwd/build/replay/java/artwork/lotus/LotusJavaSample.class" ]] ;;
        compile) [[ -s "$cwd/build/sarga/LotusDiamondRingApplication/artwork/lotus/production/LotusDiamondRingApplication.class" ]] ;;
        'compile source')
            local output="$cwd/build/sarga/CenterDiamond"
            [[ -s "$output/center-diamond.splan" &&
               -s "$output/artwork/lotus/models/diamond/CenterDiamond.class" &&
               -s "$output/artwork/lotus/models/diamond/LotusDiamondSourcePlan.class" ]] &&
                [[ "$(head -c 8 "$output/center-diamond.splan")" == SARGAPLN ]] ;;
        'compile source --jar')
            local archive="$cwd/replay-output/lotus-plans.jar" plan_entry
            plan_entry=$(unzip -p "$archive" META-INF/sarga/plans/index.json |
                jq -er '.entries[] | select(.target == ":center-diamond") | .path') || return 1
            unzip -Z1 "$archive" | grep -Fx "$plan_entry" >/dev/null &&
                unzip -Z1 "$archive" | grep -Fx 'artwork/lotus/models/diamond/CenterDiamond.class' >/dev/null &&
                unzip -Z1 "$archive" | grep -Fx 'artwork/lotus/models/diamond/LotusDiamondSourcePlan.class' >/dev/null ;;
        'convert --pipeline') [[ -s "$cwd/replay-output/LotusStudioAssets.sarga" ]] ;;
        'run plan'|'run -class component'|'run -class assembly'|'run -jar'|'run -pipeline ring'|'run -pipeline studio')
            verify_run "$label" "$cwd" "$log" ;;
        *) return 0 ;;
    esac
}

run_viewer() {
    local command_label="$1" cwd="$2" case_name="$3" capability="$4"
    shift 4
    local label="$(case_label "$command_label")"
    local started finished rc=0 log="$report_dir/logs/${label// /-}.txt" outcome='FAILED'
    require_sdk
    local viewer_help
    viewer_help=$("$launcher" view --help 2>/dev/null) || viewer_help=''
    started=$EPOCHREALTIME
    (
        if [[ "$viewer_help" != *SARGA_VIEW_NO_BROWSER* ]]; then
            print -u2 'The selected SDK lacks headless viewer support.'
            exit 2
        fi
        cd "$cwd" && SARGA_VIEW_NO_BROWSER=1 exec "$launcher" "$@"
    ) > "$log" 2>&1 &
    active_pid=$!
    track_command "$label" "$started" || exit 1
    while true; do
        if grep -q '^Open: http://127\.0\.0\.1:' "$log"; then
            if python3 - "$log" "$capability" > "${log%.txt}-viewer-proof.json" 2>> "$log" <<'PY'
import json
from pathlib import Path
import re
import sys
from urllib.parse import parse_qs, urlsplit
from urllib.request import Request, build_opener, ProxyHandler

log, expected = sys.argv[1:]
line = next(line[6:].strip() for line in Path(log).read_text().splitlines() if line.startswith("Open: http://127.0.0.1:"))
url = urlsplit(line)
assert url.scheme == "http" and url.netloc == f"127.0.0.1:{url.port}" and url.port
opener = build_opener(ProxyHandler({}))

token, = parse_qs(url.fragment)["access_token"]
assert re.fullmatch(r"[A-Za-z0-9_-]+", token)

def call(path, method="GET"):
    request = Request(f"http://{url.netloc}/api/{path}", headers={"Authorization": f"Bearer {token}"}, method=method)
    with opener.open(request, timeout=3) as response:
        return json.load(response)

try:
    session = call("session")
    assert {"id": expected, "version": 1} in session["capabilities"]
    snapshot = call("snapshot?limit=1")["projection"]
    assert snapshot["view"] == "catalogue", "Expected the project viewer catalogue"
    for asset, media in [("style.css", "text/css"), ("viewer.css", "text/css"),
                         ("app.js", "text/javascript"), ("sarga-logo.png", "image/png")]:
        with opener.open(f"http://{url.netloc}/{asset}", timeout=3) as response:
            assert response.headers.get_content_type() == media and response.read(1), asset
    print(json.dumps({"capability": expected, "revision": session["targetRevision"],
                      "assets": "available", "snapshot": "available"}))
finally:
    call("session", "DELETE")
PY
            then
                outcome='HOST READY'
            else
                outcome='OUTPUT UNVERIFIED'
            fi
            break
        fi
        if ! kill -0 "$active_pid" 2>/dev/null; then
            outcome='FAILED'
            break
        fi
        sleep 0.05
    done
    finished=$EPOCHREALTIME
    if kill -0 "$active_pid" 2>/dev/null; then
        if [[ "$outcome" != 'HOST READY' ]]; then
            stop_children "$active_pid"
        fi
    fi
    wait "$active_pid" || rc=$?
    if finish_command "$label" "$started" && ((rc != 0)); then
        outcome='FAILED (MANUAL SKIP)'
    fi
    sed -i '' -E 's/(access_token=)[[:alnum:]._%+~-]+/\1[redacted]/g; s@(http://127\.0\.0\.1:[0-9]+/)[0-9a-f]{48}(/|$)@\1[redacted]\2@g' "$log"
    if [[ "$outcome" == 'HOST READY' && "$rc" != 0 ]]; then outcome='FAILED'; fi
    if [[ "$outcome" != 'HOST READY' ]]; then retain_failure "$cwd" "$log"; fi
    record "$label" "$((finished-started))" "$outcome" "$rc" "$case_name" "$cwd" "$log" "$@"
    require_sdk
}

readonly starter="$work/lotus-sdk-starter-$timestamp"
readonly pipeline_source=src/main/pipelines/lotus-m1-studio-assets.yaml
readonly prepared="$work/prepared"
mkdir -p "$prepared" || exit 1

run_class_case() {
    local label="$1" cwd="$2" description="$3" target="$4" selected
    selected=$(operation_class "$cwd" "$target") || return 1
    run_sarga "$label" "$cwd" "$description" run -class "$selected"
}

run_prepared_case() {
    local label="$1" cwd="$2" description="$3" name="$4"
    if [[ ! -s "$prepared/$name" ]]; then
        printf '%s\t\tPREPARATION FAILED\t\tMissing required compiled input\t\t\n' "$(case_label "$label")" >> "$timings"
        case_passed=false
        suite_failed=1
        return 0
    fi
    mkdir -p "$cwd/replay-output" || return 1
    cp -p "$prepared/$name" "$cwd/replay-output/$name" || return 1
    if [[ "$label" == 'run -jar' ]]; then
        run_sarga "$label" "$cwd" "$description" run -jar "replay-output/$name"
    else
        run_sarga "$label" "$cwd" "$description" run "replay-output/$name"
    fi
}

run_compile_case() {
    local label="$1" cwd="$2" description="$3"
    mkdir -p "$cwd/replay-output" || return 1
    run_sarga "$label" "$cwd" "$description" compile src/main/sarga/artwork/lotus/production/LotusDiamondRingApplication.sarga
}

run_compile_plan_case() {
    local label="$1" cwd="$2" description="$3"
    mkdir -p "$cwd/replay-output" || return 1
    if [[ "$label" == 'compile source --jar' ]]; then
        run_sarga "$label" "$cwd" "$description" compile "$proof_source" --jar replay-output/lotus-plans.jar
        if [[ "$case_passed" == true && "$replay_phase" == cold ]]; then
            cp -p "$cwd/replay-output/lotus-plans.jar" "$prepared/" || return 1
        fi
    else
        run_sarga "$label" "$cwd" "$description" compile "$proof_source"
        if [[ "$case_passed" == true && "$replay_phase" == cold ]]; then
            cp -p "$cwd/build/sarga/CenterDiamond/center-diamond.splan" "$prepared/" || return 1
        fi
    fi
}

run_convert_case() {
    local cwd="$2" output
    output="$cwd/replay-output/LotusStudioAssets.sarga"
    mkdir -p "$cwd/replay-output" || return 1
    run_sarga "$@" convert --pipeline "$pipeline_source" --to sarga --output "$output"
}

finish_report() {
    if [[ "$keep_work" == true ]]; then printf '%s\t%s\t%s\n' "$work" "$sdk" "$syntax" > "$report_dir/cache-workspace.tsv"; fi
    print -r -- "Completed report: $timings"
    exit "$suite_failed"
}

if [[ "$syntax" == java ]]; then
    run_sarga '--version' "$project_copy" 'version' --version
    run_sarga '--help' "$project_copy" 'root help' --help
    run_sarga 'modules' "$project_copy" 'group help' modules --help
    run_sarga 'modules list' "$project_copy" 'all installed capabilities' modules list --page-size 100
    run_sarga 'modules search' "$project_copy" 'Blender capabilities' modules search blender
    run_sarga 'run --help' "$project_copy" 'help for compiled run modes' run --help
    run_sarga 'view --help' "$project_copy" 'help for the project viewer' view --help
    cache_pair 'compile Java starter' run_sarga 'compile the Java starter to JVM bytecode' \
        compile src/main/java --dialect java --output build/replay/java
    finish_report
fi

case "$selection" in
    assembly)
        run_class_case 'run -class assembly' "$project_copy/lotus-ring" 'publish the full ring from its typed assembly class' "$assembly_id"
        finish_report ;;
    component)
        run_class_case 'run -class component' "$project_copy/lotus-ring" "publish the declared $component class" "$component"
        finish_report ;;
    failing)
        run_class_case 'run -class assembly' "$project_copy/lotus-ring" 'publish the full ring from its typed assembly class' "$assembly_id"
        run_sarga 'run -pipeline ring' "$project_copy/lotus-ring" 'publish the declared ring pipeline' run -pipeline :lotus-m1-ring
        finish_report ;;
    ring)
        run_sarga 'run -pipeline ring' "$project_copy/lotus-ring" 'publish the declared ring pipeline' run -pipeline :lotus-m1-ring
        finish_report ;;
esac

run_sarga '--version' "$project" 'version' --version
run_sarga '--help' "$project" 'root help' --help
run_sarga 'modules' "$project" 'group help' modules --help
run_sarga 'modules list' "$project" 'all installed capabilities' modules list --page-size 100
run_sarga 'modules search' "$project" 'Blender capabilities' modules search blender
run_sarga 'run --help' "$project" 'help for compiled run modes' run --help
run_sarga 'view --help' "$project" 'help for the project viewer' view --help
run_sarga 'init' "$project" 'create a new scratch starter' init "$starter"

cache_pair compile run_compile_case 'compile LotusDiamondRingApplication.sarga to JVM bytecode'
cache_pair 'compile source' run_compile_plan_case 'compile CenterDiamond.sarga to class files and a standalone plan'
cache_pair 'compile source --jar' run_compile_plan_case 'package CenterDiamond.sarga classes and plan in a JAR'
cache_pair 'convert --pipeline' run_convert_case 'convert Lotus studio source to Sarga'
cache_pair resolve run_sarga 'resolve dependencies without updating locks' resolve
cache_pair inspect run_sarga 'inspect current main target' inspect --target :main
cache_pair view run_viewer 'open the project viewer and read its storyboard catalogue' sarga.project.viewer view

cache_pair 'run plan' run_prepared_case 'publish the center diamond from an existing plan' center-diamond.splan
cache_pair 'run -class component' run_class_case 'publish the center diamond from its typed class' "$proof_component"
cache_pair 'run -jar' run_prepared_case 'publish the center diamond from an existing JAR plan' lotus-plans.jar
cache_pair 'run -class assembly' run_class_case 'publish the full ring from its typed assembly class' "$assembly_id"
if [[ "$skip_pipelines" == true ]]; then
    for pipeline in ring studio; do
        for phase in cold warm; do
            printf 'run -pipeline %s %s\t\tSKIPPED\t\tPipeline execution deferred for this pass\t-\t-\n' "$pipeline" "$phase" >> "$timings"
            printf 'run -pipeline %s %s  SKIPPED\n' "$pipeline" "$phase"
        done
    done
else
    cache_pair 'run -pipeline ring' run_sarga 'publish the ring to the declared result path' run -pipeline :lotus-m1-ring
    cache_pair 'run -pipeline studio' run_sarga 'publish the eight declared studio outputs' run -pipeline :lotus-m1-studio-assets
fi
finish_report
