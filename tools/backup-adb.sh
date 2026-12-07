#!/usr/bin/env bash
# For the debuggable APK only. Local, offline backup; never commit the resulting archive.
set -euo pipefail
pkg=es.comanda.app
if [ "$#" -ne 2 ]; then echo "Uso: $0 backup|restore /ruta/privada/comanda-data.tar" >&2; exit 2; fi
mode=$1; archive=$2
command -v adb >/dev/null; command -v python3 >/dev/null
verify(){
  python3 - "$1" <<'PY'
import sys, tarfile, pathlib, tempfile, sqlite3, shutil
with tarfile.open(sys.argv[1], 'r:') as t:
    seen=set()
    for member in t.getmembers():
        p=pathlib.PurePosixPath(member.name)
        if p.is_absolute() or '..' in p.parts or not p.parts or p.parts[0] not in ('databases','files') or not (member.isfile() or member.isdir()):
            raise SystemExit('Archivo no válido: '+member.name)
        if str(p) in seen: raise SystemExit('Entrada duplicada: '+member.name)
        seen.add(str(p))
    if 'databases/comanda.db' not in seen: raise SystemExit('No contiene comanda.db')
    with tempfile.TemporaryDirectory() as work:
        for name in ('databases/comanda.db','databases/comanda.db-wal','databases/comanda.db-shm'):
            if name in seen:
                member=next(m for m in t.getmembers() if str(pathlib.PurePosixPath(m.name))==name)
                if not member.isfile(): raise SystemExit('Entrada SQLite inválida')
                with t.extractfile(member) as src, open(pathlib.Path(work)/pathlib.PurePosixPath(name).name,'wb') as dst: shutil.copyfileobj(src,dst)
        with sqlite3.connect(pathlib.Path(work)/'comanda.db') as db:
            if db.execute('PRAGMA quick_check').fetchall()!=[('ok',)]: raise SystemExit('Comprobación de SQLite fallida')
            for table in ('orders','products','meta'): db.execute(f'SELECT count(*) FROM {table}').fetchone()
            print('Copia SQLite comprobada; esquema',db.execute('PRAGMA user_version').fetchone()[0])
PY
}
adb get-state >/dev/null
adb shell run-as "$pkg" id >/dev/null || { echo 'No se puede acceder a la aplicación debug. No desinstales.' >&2; exit 1; }
adb shell am force-stop "$pkg"
case "$mode" in
  backup)
    [ ! -e "$archive" ] || { echo 'El destino ya existe; escoge otro.' >&2; exit 1; }
    umask 077
    temp=$(mktemp "${archive}.partial.XXXXXX"); trap 'rm -f "$temp"' EXIT
    adb exec-out run-as "$pkg" tar -cf - databases files > "$temp"
    verify "$temp"
    mv "$temp" "$archive"
    echo "Copia local: $archive. Conserva este archivo antes de actualizar."
    ;;
  restore)
    verify "$archive"
    if adb shell run-as "$pkg" test -e databases/comanda.db; then echo 'La instalación destino ya tiene datos; se cancela para no sobrescribirlos.' >&2; exit 1; fi
    adb shell -T run-as "$pkg" tar -xf - < "$archive"
    adb shell run-as "$pkg" test -s databases/comanda.db
    echo 'Datos restaurados. Abre la app para que Room aplique la migración.'
    ;;
  *) echo 'Modo inválido.' >&2; exit 2;;
esac
