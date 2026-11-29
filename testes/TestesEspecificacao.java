import java.util.concurrent.Callable;

/**
 * Suite 2 — testes de ESPECIFICACAO (comportamento correto esperado).
 *
 * Usa somente a API publica comum as duas versoes (construtor, processar,
 * calcularAcrescimo, getUltimoTotal), entao e compilada e executada duas vezes:
 *   - com original/ -> os casos E* FALHAM de proposito: cada falha demonstra um
 *     defeito registrado na analise estatica (codigo Rnn);
 *   - com revisado/ -> todos os casos devem PASSAR, comprovando as correcoes.
 * Os casos N* sao regras de negocio que a revisao precisa preservar; devem
 * passar nas duas versoes (teste de regressao).
 *
 * @author Mateus Coelho Cardoso - RA 250855
 */
public class TestesEspecificacao {

    /** Executa a chamada e descreve retorno (ou excecao) + estado final do objeto. */
    static String tentar(ProcessadorPedidos p, Callable<Boolean> chamada) {
        String r;
        try {
            r = "retorna " + chamada.call();
        } catch (Exception e) {
            r = "lanca " + e.getClass().getSimpleName();
        }
        return r + "; ultimoTotal=" + p.getUltimoTotal();
    }

    /** Igual a tentar(), mas com o total em centavos (tolera diferencas de ponto flutuante). */
    static String tentarCentavos(ProcessadorPedidos p, Callable<Boolean> chamada) {
        String r;
        try {
            r = "retorna " + chamada.call();
        } catch (Exception e) {
            r = "lanca " + e.getClass().getSimpleName();
        }
        return r + "; ultimoTotal=" + String.format(java.util.Locale.ROOT, "%.2f", p.getUltimoTotal());
    }

    static ProcessadorPedidos comPedidoAprovado() {
        ProcessadorPedidos p = new ProcessadorPedidos();
        p.processar(new double[]{50}, "PIX", false, 1);
        return p;
    }

    public static void main(String[] args) {
        Verificador t = new Verificador("SUITE 2 - ESPECIFICACAO");
        final String NOVA = "instancia nova";
        final String IAE = "lanca IllegalArgumentException; ultimoTotal=0.0";

        // ---------------- E*: defeitos do original (devem falhar no original) ----------------
        t.caso("E01", "processar", "CB6 [R05/R06]", "pedido anterior {50} PIX aprovado", "precos=null, PIX, vip=false, 1x",
                IAE, () -> { ProcessadorPedidos p = comPedidoAprovado();
                    return tentar(p, () -> p.processar(null, "PIX", false, 1)); });
        t.caso("E02", "processar", "CB7 [R05/R06]", "pedido anterior {50} PIX aprovado", "precos={80}, pagamento=null, vip=false, 1x",
                IAE, () -> { ProcessadorPedidos p = comPedidoAprovado();
                    return tentar(p, () -> p.processar(new double[]{80}, null, false, 1)); });
        t.caso("E03", "processar", "CB6 [R04/R06]", NOVA, "precos=null, PIX, vip=false, 1x",
                IAE, () -> { ProcessadorPedidos p = new ProcessadorPedidos();
                    return tentar(p, () -> p.processar(null, "PIX", false, 1)); });
        t.caso("E04", "calcularAcrescimo", "excecao no switch [R01]", NOVA, "pagamento=null, subtotal=100, parcelas=1",
                "lanca IllegalArgumentException",
                () -> Verificador.valor(new ProcessadorPedidos().calcularAcrescimo(null, 100, 1)));
        t.caso("E05", "processar", "CB2 + C4 [R03]", NOVA, "precos={100}, pagamento=\"credito\", vip=false, 1x",
                "retorna true; ultimoTotal=103.0", () -> { ProcessadorPedidos p = new ProcessadorPedidos();
                    return tentar(p, () -> p.processar(new double[]{100}, "credito", false, 1)); });
        t.caso("E06", "processar", "CB2 + C4 [R02]", NOVA, "precos={100}, pagamento=\"BOLETO\", vip=false, 1x",
                IAE, () -> { ProcessadorPedidos p = new ProcessadorPedidos();
                    return tentar(p, () -> p.processar(new double[]{100}, "BOLETO", false, 1)); });
        t.caso("E07", "processar", "laco T/F no no 5 [R08]", NOVA, "precos={100,-30}, PIX, vip=false, 1x",
                IAE, () -> { ProcessadorPedidos p = new ProcessadorPedidos();
                    return tentar(p, () -> p.processar(new double[]{100, -30}, "PIX", false, 1)); });
        t.caso("E08", "processar", "CB1 [R12]", NOVA, "precos={}, PIX, vip=false, 1x",
                IAE, () -> { ProcessadorPedidos p = new ProcessadorPedidos();
                    return tentar(p, () -> p.processar(new double[]{}, "PIX", false, 1)); });
        t.caso("E09", "processar", "CB2 [R14]", NOVA, "precos={+Infinity}, PIX, vip=false, 1x",
                IAE, () -> { ProcessadorPedidos p = new ProcessadorPedidos();
                    return tentar(p, () -> p.processar(new double[]{Double.POSITIVE_INFINITY}, "PIX", false, 1)); });
        t.caso("E10", "processar", "laco F/T no no 5 [R14]", NOVA, "precos={NaN,10}, PIX, vip=false, 1x",
                IAE, () -> { ProcessadorPedidos p = new ProcessadorPedidos();
                    return tentar(p, () -> p.processar(new double[]{Double.NaN, 10}, "PIX", false, 1)); });
        t.caso("E11", "processar", "CB2 + C3 [R09]", NOVA, "precos={100}, CREDITO, vip=false, parcelas=0",
                IAE, () -> { ProcessadorPedidos p = new ProcessadorPedidos();
                    return tentar(p, () -> p.processar(new double[]{100}, "CREDITO", false, 0)); });
        t.caso("E12", "processar", "CB2 + C1 [R09]", NOVA, "precos={100}, PIX, vip=false, parcelas=3",
                IAE, () -> { ProcessadorPedidos p = new ProcessadorPedidos();
                    return tentar(p, () -> p.processar(new double[]{100}, "PIX", false, 3)); });
        t.caso("E13", "processar", "CB2 + C2 [R09]", NOVA, "precos={100}, CREDITO, vip=false, parcelas=13",
                IAE, () -> { ProcessadorPedidos p = new ProcessadorPedidos();
                    return tentar(p, () -> p.processar(new double[]{100}, "CREDITO", false, 13)); });
        t.caso("E14", "processar", "CB2 + C1 [R10]", NOVA, "precos={0.1,0.2}, PIX, vip=false, 1x",
                "retorna true; ultimoTotal=0.3", () -> { ProcessadorPedidos p = new ProcessadorPedidos();
                    return tentar(p, () -> p.processar(new double[]{0.1, 0.2}, "PIX", false, 1)); });
        t.caso("E15", "calcularAcrescimo", "C3 [R11]", NOVA, "pagamento=\"CREDITO\", subtotal=-100, parcelas=1",
                "lanca IllegalArgumentException",
                () -> Verificador.valor(new ProcessadorPedidos().calcularAcrescimo("CREDITO", -100, 1)));
        t.caso("E16", "processar", "CB2 [R12/R15]", NOVA, "precos={0}, PIX, vip=false, 1x",
                "retorna false; ultimoTotal=0.0", () -> { ProcessadorPedidos p = new ProcessadorPedidos();
                    return tentar(p, () -> p.processar(new double[]{0}, "PIX", false, 1)); });
        t.caso("E17", "processar", "CB4 + C1 [R10]", NOVA, "precos={100.01}, PIX, vip=true, 1x",
                "retorna true; ultimoTotal=90.01", () -> { ProcessadorPedidos p = new ProcessadorPedidos();
                    return tentar(p, () -> p.processar(new double[]{100.01}, "PIX", true, 1)); });

        // ---------------- N*: regras preservadas (devem passar nas duas versoes) ----------------
        t.caso("N01", "processar", "CB4 + C2", NOVA, "precos={50,60}, CREDITO, vip=true, 3x",
                "retorna true; ultimoTotal=106.92", () -> { ProcessadorPedidos p = new ProcessadorPedidos();
                    return tentarCentavos(p, () -> p.processar(new double[]{50, 60}, "CREDITO", true, 3)); });
        t.caso("N02", "processar", "CB2 + C1 (limite VIP = 100)", NOVA, "precos={100}, PIX, vip=true, 1x",
                "retorna true; ultimoTotal=100.00", () -> { ProcessadorPedidos p = new ProcessadorPedidos();
                    return tentarCentavos(p, () -> p.processar(new double[]{100}, "PIX", true, 1)); });
        t.caso("N03", "processar", "CB2 + C3", NOVA, "precos={200}, CREDITO, vip=false, 1x",
                "retorna true; ultimoTotal=206.00", () -> { ProcessadorPedidos p = new ProcessadorPedidos();
                    return tentarCentavos(p, () -> p.processar(new double[]{200}, "CREDITO", false, 1)); });
        t.caso("N04", "processar", "CB2 + C2 (limite parcelas=2)", NOVA, "precos={100}, CREDITO, vip=false, 2x",
                "retorna true; ultimoTotal=108.00", () -> { ProcessadorPedidos p = new ProcessadorPedidos();
                    return tentarCentavos(p, () -> p.processar(new double[]{100}, "CREDITO", false, 2)); });
        t.caso("N05", "processar", "CB2 + C2 (limite parcelas=12)", NOVA, "precos={100}, CREDITO, vip=false, 12x",
                "retorna true; ultimoTotal=108.00", () -> { ProcessadorPedidos p = new ProcessadorPedidos();
                    return tentarCentavos(p, () -> p.processar(new double[]{100}, "CREDITO", false, 12)); });
        t.caso("N06", "calcularAcrescimo", "C1", NOVA, "pagamento=\"PIX\", subtotal=100, parcelas=1",
                "retorna 0.0", () -> Verificador.valor(new ProcessadorPedidos().calcularAcrescimo("PIX", 100, 1)));
        t.caso("N07", "processar", "CB2 -> CB2 + C3", "pedido anterior {50} PIX aprovado", "precos={80}, CREDITO, vip=false, 1x",
                "retorna true; ultimoTotal=82.40", () -> { ProcessadorPedidos p = comPedidoAprovado();
                    return tentarCentavos(p, () -> p.processar(new double[]{80}, "CREDITO", false, 1)); });
        t.caso("N08", "processar", "CB4 + C1", NOVA, "precos={150}, PIX, vip=true, 1x",
                "retorna true; ultimoTotal=135.00", () -> { ProcessadorPedidos p = new ProcessadorPedidos();
                    return tentarCentavos(p, () -> p.processar(new double[]{150}, "PIX", true, 1)); });

        System.exit(t.finalizar());
    }
}
