/**
 * Suite 1 — testes de CAMINHO (caixa branca) sobre o codigo ORIGINAL.
 *
 * Compilada apenas com original/ProcessadorPedidos.java. Cada caso forca um
 * caminho basico do grafo (README, secao 6) e o "esperado" e o comportamento
 * previsto pela leitura do codigo original — por isso estes testes PASSAM
 * mesmo quando o comportamento e um defeito (testes de caracterizacao). Os
 * defeitos sao cobrados na suite TestesEspecificacao.
 *
 * Caminhos que dependem de condicoes dificeis de induzir usam dubles de teste
 * (subclasses que sobrescrevem calcularAcrescimo).
 *
 * @author Mateus Coelho Cardoso - RA 250855
 */
public class TestesCaminhos {

    /** Duble (stub): forca acrescimo negativo para tornar "total < 0" alcancavel (CB5). */
    static class StubAcrescimoNegativo extends ProcessadorPedidos {
        @Override
        public double calcularAcrescimo(String pagamento, double subtotal, int parcelas) {
            return -1000.0;
        }
    }

    /** Duble (stub): simula falha interna inesperada dentro do try (CB7 por outra excecao). */
    static class StubFalhaInterna extends ProcessadorPedidos {
        boolean falhar;

        @Override
        public double calcularAcrescimo(String pagamento, double subtotal, int parcelas) {
            if (falhar) {
                throw new IllegalStateException("falha simulada no calculo do acrescimo");
            }
            return super.calcularAcrescimo(pagamento, subtotal, parcelas);
        }
    }

    public static void main(String[] args) {
        Verificador t = new Verificador("SUITE 1 - CAMINHOS BASICOS (original)");
        final String NOVA = "instancia nova";

        // ---------------- calcularAcrescimo: V(G) = 4 -> C1..C4 ----------------
        t.caso("CT-A1", "calcularAcrescimo", "C1", NOVA, "pagamento=\"PIX\", subtotal=100, parcelas=1",
                "retorna 0.0", () -> Verificador.valor(new ProcessadorPedidos().calcularAcrescimo("PIX", 100, 1)));
        t.caso("CT-A2", "calcularAcrescimo", "C2", NOVA, "pagamento=\"CREDITO\", subtotal=100, parcelas=3",
                "retorna 8.0", () -> Verificador.valor(new ProcessadorPedidos().calcularAcrescimo("CREDITO", 100, 3)));
        t.caso("CT-A3", "calcularAcrescimo", "C3", NOVA, "pagamento=\"CREDITO\", subtotal=100, parcelas=1",
                "retorna 3.0", () -> Verificador.valor(new ProcessadorPedidos().calcularAcrescimo("CREDITO", 100, 1)));
        t.caso("CT-A4", "calcularAcrescimo", "C4", NOVA, "pagamento=\"BOLETO\", subtotal=100, parcelas=1",
                "retorna 0.0", () -> Verificador.valor(new ProcessadorPedidos().calcularAcrescimo("BOLETO", 100, 1)));
        // limites / entradas invalidas que reusam os mesmos caminhos
        t.caso("CT-A5", "calcularAcrescimo", "C2 (limite parcelas=2)", NOVA, "pagamento=\"CREDITO\", subtotal=100, parcelas=2",
                "retorna 8.0", () -> Verificador.valor(new ProcessadorPedidos().calcularAcrescimo("CREDITO", 100, 2)));
        t.caso("CT-A6", "calcularAcrescimo", "C3 (parcelas=0, invalido)", NOVA, "pagamento=\"CREDITO\", subtotal=100, parcelas=0",
                "retorna 3.0", () -> Verificador.valor(new ProcessadorPedidos().calcularAcrescimo("CREDITO", 100, 0)));
        t.caso("CT-A7", "calcularAcrescimo", "C4 (minusculas)", NOVA, "pagamento=\"credito\", subtotal=100, parcelas=3",
                "retorna 0.0", () -> Verificador.valor(new ProcessadorPedidos().calcularAcrescimo("credito", 100, 3)));
        t.caso("CT-A8", "calcularAcrescimo", "excecao no no 3 (propagada)", NOVA, "pagamento=null, subtotal=100, parcelas=1",
                "lanca NullPointerException", () -> Verificador.valor(new ProcessadorPedidos().calcularAcrescimo(null, 100, 1)));

        // ---------------- processar: V(G) = 7 -> CB1..CB7 ----------------
        t.caso("CT-P1", "processar", "CB1", NOVA, "precos={}, PIX, vip=false, 1x",
                "retorna true; ultimoTotal=0.0", () -> {
                    ProcessadorPedidos p = new ProcessadorPedidos();
                    return Verificador.resultado(p.processar(new double[]{}, "PIX", false, 1), p);
                });
        t.caso("CT-P2", "processar", "CB2 + C1", NOVA, "precos={50}, PIX, vip=false, 1x",
                "retorna true; ultimoTotal=50.0", () -> {
                    ProcessadorPedidos p = new ProcessadorPedidos();
                    return Verificador.resultado(p.processar(new double[]{50}, "PIX", false, 1), p);
                });
        t.caso("CT-P3", "processar", "CB3", NOVA, "precos={-10}, PIX, vip=false, 1x",
                "retorna true; ultimoTotal=0.0", () -> {
                    ProcessadorPedidos p = new ProcessadorPedidos();
                    return Verificador.resultado(p.processar(new double[]{-10}, "PIX", false, 1), p);
                });
        t.caso("CT-P4", "processar", "CB4 + C1", NOVA, "precos={150}, PIX, vip=true, 1x",
                "retorna true; ultimoTotal=135.0", () -> {
                    ProcessadorPedidos p = new ProcessadorPedidos();
                    return Verificador.resultado(p.processar(new double[]{150}, "PIX", true, 1), p);
                });
        t.caso("CT-P5", "processar", "CB5 (duble)", NOVA + " de StubAcrescimoNegativo (acrescimo=-1000)",
                "precos={50}, PIX, vip=false, 1x",
                "retorna false; ultimoTotal=0.0", () -> {
                    ProcessadorPedidos p = new StubAcrescimoNegativo();
                    return Verificador.resultado(p.processar(new double[]{50}, "PIX", false, 1), p);
                });
        t.caso("CT-P6", "processar", "CB6", NOVA, "precos=null, PIX, vip=false, 1x",
                "retorna false; ultimoTotal=0.0", () -> {
                    ProcessadorPedidos p = new ProcessadorPedidos();
                    return Verificador.resultado(p.processar(null, "PIX", false, 1), p);
                });
        t.caso("CT-P7", "processar", "CB7 (NPE em calcularAcrescimo)", NOVA, "precos={50}, pagamento=null, vip=false, 1x",
                "retorna false; ultimoTotal=0.0", () -> {
                    ProcessadorPedidos p = new ProcessadorPedidos();
                    return Verificador.resultado(p.processar(new double[]{50}, null, false, 1), p);
                });

        // ---------------- interacao entre os metodos e estado ----------------
        t.caso("CT-P8", "processar", "CB2 -> CB6", "pedido anterior {50} PIX aprovado",
                "precos=null, PIX, vip=false, 1x",
                "retorna true; ultimoTotal=50.0", () -> {
                    ProcessadorPedidos p = new ProcessadorPedidos();
                    p.processar(new double[]{50}, "PIX", false, 1);
                    return Verificador.resultado(p.processar(null, "PIX", false, 1), p);
                });
        t.caso("CT-P9", "processar", "CB2 -> CB7", "pedido anterior {50} PIX aprovado",
                "precos={80}, pagamento=null, vip=false, 1x",
                "retorna true; ultimoTotal=50.0", () -> {
                    ProcessadorPedidos p = new ProcessadorPedidos();
                    p.processar(new double[]{50}, "PIX", false, 1);
                    return Verificador.resultado(p.processar(new double[]{80}, null, false, 1), p);
                });
        t.caso("CT-P10", "processar", "CB2 -> CB7 (duble)", "StubFalhaInterna; pedido anterior {50} aprovado; depois falhar=true",
                "precos={80}, PIX, vip=false, 1x",
                "retorna true; ultimoTotal=50.0", () -> {
                    StubFalhaInterna p = new StubFalhaInterna();
                    p.processar(new double[]{50}, "PIX", false, 1);
                    p.falhar = true;
                    return Verificador.resultado(p.processar(new double[]{80}, "PIX", false, 1), p);
                });
        t.caso("CT-P11", "processar", "CB4 + C2", NOVA, "precos={50,60}, CREDITO, vip=true, 3x",
                "retorna true; ultimoTotal=106.92", () -> {
                    ProcessadorPedidos p = new ProcessadorPedidos();
                    return Verificador.resultado(p.processar(new double[]{50, 60}, "CREDITO", true, 3), p);
                });
        t.caso("CT-P12", "processar", "CB2 + C3", NOVA, "precos={200}, CREDITO, vip=false, 1x",
                "retorna true; ultimoTotal=206.0", () -> {
                    ProcessadorPedidos p = new ProcessadorPedidos();
                    return Verificador.resultado(p.processar(new double[]{200}, "CREDITO", false, 1), p);
                });
        t.caso("CT-P13", "processar", "CB2 + C4", NOVA, "precos={200}, BOLETO, vip=false, 1x",
                "retorna true; ultimoTotal=200.0", () -> {
                    ProcessadorPedidos p = new ProcessadorPedidos();
                    return Verificador.resultado(p.processar(new double[]{200}, "BOLETO", false, 1), p);
                });
        // cobertura das condicoes do no 8 (vip && subtotal > 100)
        t.caso("CT-P14", "processar", "CB2 (vip=T, subtotal=100: limite)", NOVA, "precos={100}, PIX, vip=true, 1x",
                "retorna true; ultimoTotal=100.0", () -> {
                    ProcessadorPedidos p = new ProcessadorPedidos();
                    return Verificador.resultado(p.processar(new double[]{100}, "PIX", true, 1), p);
                });
        t.caso("CT-P15", "processar", "CB2 (vip=F, subtotal>100)", NOVA, "precos={150}, PIX, vip=false, 1x",
                "retorna true; ultimoTotal=150.0", () -> {
                    ProcessadorPedidos p = new ProcessadorPedidos();
                    return Verificador.resultado(p.processar(new double[]{150}, "PIX", false, 1), p);
                });
        t.caso("CT-P16", "processar", "laco com 3 iteracoes (T,F,T no no 5)", NOVA, "precos={30,-5,20}, PIX, vip=false, 1x",
                "retorna true; ultimoTotal=50.0", () -> {
                    ProcessadorPedidos p = new ProcessadorPedidos();
                    return Verificador.resultado(p.processar(new double[]{30, -5, 20}, "PIX", false, 1), p);
                });

        System.exit(t.finalizar());
    }
}
