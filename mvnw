#!/usr/bin/env sh
set -e

if command -v mvn >/dev/null 2>&1; then
  exec mvn "$@"
fi

MAVEN_VERSION="3.9.9"
MAVEN_HOME_LOCAL="${HOME}/.m2/wrapper/dists/apache-maven-${MAVEN_VERSION}"
MAVEN_BIN="${MAVEN_HOME_LOCAL}/apache-maven-${MAVEN_VERSION}/bin/mvn"
MAVEN_ZIP="${MAVEN_HOME_LOCAL}/apache-maven-${MAVEN_VERSION}-bin.zip"
MAVEN_URL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/${MAVEN_VERSION}/apache-maven-${MAVEN_VERSION}-bin.zip"

if [ ! -x "$MAVEN_BIN" ]; then
  echo "Maven no está instalado. Descargando Maven ${MAVEN_VERSION} una sola vez..."
  mkdir -p "$MAVEN_HOME_LOCAL"
  if command -v curl >/dev/null 2>&1; then
    curl -fL "$MAVEN_URL" -o "$MAVEN_ZIP"
  elif command -v wget >/dev/null 2>&1; then
    wget "$MAVEN_URL" -O "$MAVEN_ZIP"
  else
    echo "Instale curl, wget o Maven." >&2
    exit 1
  fi
  if command -v unzip >/dev/null 2>&1; then
    unzip -q -o "$MAVEN_ZIP" -d "$MAVEN_HOME_LOCAL"
  else
    echo "Se necesita unzip para extraer Maven." >&2
    exit 1
  fi
  chmod +x "$MAVEN_BIN"
fi

exec "$MAVEN_BIN" "$@"
