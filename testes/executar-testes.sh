#!/usr/bin/env sh
# Compila as duas versoes e executa as suites de teste, salvando as saidas em evidencias/.
# Autor: Mateus Coelho Cardoso - RA 250855
# Uso (Linux/macOS/Git Bash, na raiz do repositorio):  sh testes/executar-testes.sh
# Requisito: JDK 11+ (javac e java no PATH). Nenhuma dependencia externa.
set -u
cd "$(dirname "$0")/.."
# classes compiladas vao para uma pasta temporaria, fora do repositorio
build=$(mktemp -d)
trap 'rm -rf "$build"' EXIT

mkdir -p "$build/original" "$build/revisado" evidencias

echo ">> Compilando original/ + testes"
javac -encoding UTF-8 -d "$build/original" original/ProcessadorPedidos.java \
  testes/Verificador.java testes/TestesCaminhos.java testes/TestesEspecificacao.java || exit 1

echo ">> Compilando revisado/ + testes"
javac -encoding UTF-8 -d "$build/revisado" revisado/ProcessadorPedidos.java \
  testes/Verificador.java testes/TestesEspecificacao.java || exit 1

ok=0
suite() { # classpath classe arquivo codigoEsperado
  java -cp "$1" "$2" > "evidencias/$3"
  codigo=$?
  echo "codigo de saida: $codigo (esperado: $4)" >> "evidencias/$3"
  cat "evidencias/$3"
  [ "$codigo" -eq "$4" ] || ok=1
}

suite "$build/original" TestesCaminhos      1-caminhos-original.txt      0  # todos passam
suite "$build/original" TestesEspecificacao 2-especificacao-original.txt 1  # E* falham de proposito
suite "$build/revisado" TestesEspecificacao 3-especificacao-revisado.txt 0  # todos passam

if [ "$ok" -eq 0 ]; then echo ">> RESULTADO GERAL: conforme o esperado"; else echo ">> RESULTADO GERAL: divergente do esperado"; exit 1; fi
