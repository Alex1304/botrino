set -euo pipefail
elf_magic() {
  od -An -N4 -tx1 "$1" | tr -d ' \n' | grep -qx 7f454c46
}
launcher="$DELIVERY_DIR/bin/$PARENT_ARTIFACT"
target="$launcher"
if ! elf_magic "$target"; then
  target="$DELIVERY_DIR/bin/java"
fi
elf_magic "$target" || { echo 'jlink runtime is not a Linux ELF binary' >&2; exit 1; }
if ! ldd "$target" | grep -q ld-linux; then
  echo 'jlink runtime is not a glibc ELF binary' >&2
  exit 1
fi
touch "$LIBS_DIR/.keep"
ldd "$target" | awk '/=>/ { print $3 } /^[[:space:]]*\// { print $1 }' | while read -r lib; do
  [ -n "$lib" ] || continue
  [ -e "$lib" ] || continue
  dest="$LIBS_DIR$lib"
  mkdir -p "$(dirname "$dest")"
  cp -aL "$lib" "$dest"
done
