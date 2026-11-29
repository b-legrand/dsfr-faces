#!/bin/sh
# Inventaire AVANT migration (ne modifie rien) : balises rich: / a4j: prises en charge ou non, fonctions EL,
# classes Java org.richfaces, API JavaScript RichFaces, jQuery, CSS rf-*, skins, configuration.
# Voir docs/migration-richfaces.md, « Inventaire avant migration ».
#   scripts/inventory-richfaces.sh [--all] <dossier|fichier>...
# Nécessite Java 17+, et le jar dsfr-faces-migrate : à côté du script (archive d'une release GitHub) ou
# construit dans le dépôt (mvn -pl dsfr-faces-migrate package).
set -eu

here=$(cd "$(dirname "$0")" && pwd)
jar=$(ls "$here"/dsfr-faces-migrate-*.jar "$here"/../dsfr-faces-migrate/target/dsfr-faces-migrate-*.jar 2>/dev/null \
    | grep -v -e '-sources\.jar$' -e '-javadoc\.jar$' | head -n 1 || true)
if [ -z "$jar" ]; then
    echo "jar introuvable : le placer à côté du script, ou lancer mvn -pl dsfr-faces-migrate package" >&2
    exit 2
fi
exec java -jar "$jar" --inventory "$@"
