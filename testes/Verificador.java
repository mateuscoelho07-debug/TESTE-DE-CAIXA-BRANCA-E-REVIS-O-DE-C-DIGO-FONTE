import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * Mini-framework de testes (sem dependencias externas) usado pelas suites
 * TestesCaminhos e TestesEspecificacao.
 *
 * Cada caso registra: ID, metodo, caminho(s) coberto(s), pre-condicao, entrada,
 * resultado esperado e resultado observado. A comparacao e por igualdade exata
 * de texto, entao o "observado" impresso e exatamente o que foi comparado.
 *
 * @author Mateus Coelho Cardoso - RA 250855
 */
final class Verificador {

    private final String suite;
    private final List<String> falhas = new ArrayList<>();
    private int total;

    Verificador(String suite) {
        this.suite = suite;
        // Mostra apenas o nome da pasta compilada (build/original ou build/revisado),
        // sem o caminho absoluto da maquina, para nao expor dados locais nas evidencias.
        String pasta;
        try {
            pasta = java.nio.file.Paths.get(ProcessadorPedidos.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI()).getFileName().toString();
        } catch (Exception e) {
            pasta = "?";
        }
        System.out.println("=== " + suite + " | JDK " + System.getProperty("java.version")
                + " | implementacao: build/" + pasta + " ===");
    }

    /**
     * Executa um caso. Excecoes lancadas pelo teste viram o texto
     * "lanca NomeDaExcecao", para que tambem possam ser comparadas.
     */
    void caso(String id, String metodo, String caminho, String preCondicao, String entrada,
              String esperado, Callable<String> execucao) {
        total++;
        String observado;
        try {
            observado = execucao.call();
        } catch (Throwable e) {
            observado = "lanca " + e.getClass().getSimpleName();
        }
        boolean passou = esperado.equals(observado);
        if (!passou) {
            falhas.add(id);
        }
        System.out.println((passou ? "[PASSOU] " : "[FALHOU] ") + id
                + " | metodo: " + metodo
                + " | caminho: " + caminho
                + " | pre-condicao: " + preCondicao
                + " | entrada: " + entrada
                + " | esperado: " + esperado
                + " | observado: " + observado);
    }

    /** Resumo final; devolve o codigo de saida (0 = tudo passou). */
    int finalizar() {
        System.out.println("--- " + suite + ": " + total + " casos, "
                + (total - falhas.size()) + " passaram, " + falhas.size() + " falharam"
                + (falhas.isEmpty() ? "" : " " + falhas) + " ---");
        System.out.println();
        return falhas.isEmpty() ? 0 : 1;
    }

    // ------------------------------------------------------------ formatadores

    /** Retorno + total exato em double (mostra erros de ponto flutuante). */
    static String resultado(boolean retorno, ProcessadorPedidos p) {
        return "retorna " + retorno + "; ultimoTotal=" + p.getUltimoTotal();
    }

    /** Retorno + total formatado em centavos (regras de negocio, tolerancia de arredondamento). */
    static String resultadoCentavos(boolean retorno, ProcessadorPedidos p) {
        return "retorna " + retorno + "; ultimoTotal=" + String.format(java.util.Locale.ROOT, "%.2f", p.getUltimoTotal());
    }

    static String valor(double v) {
        return "retorna " + v;
    }
}
