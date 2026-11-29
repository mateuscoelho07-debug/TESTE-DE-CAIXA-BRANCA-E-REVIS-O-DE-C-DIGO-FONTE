import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Processa pedidos: soma os precos dos itens, aplica o desconto VIP e o
 * acrescimo da forma de pagamento, e registra o resultado da ultima chamada.
 *
 * <p><b>Versao revisada</b> do cenario 3 (processamento de pedidos). A copia
 * original, sem alteracoes, esta em {@code original/ProcessadorPedidos.java}.
 * As assinaturas publicas foram mantidas para que os mesmos testes rodem nas
 * duas versoes. Os comentarios {@code [Rn]} apontam o problema da analise
 * estatica (planilha / README) que cada trecho corrige.</p>
 *
 * <p>Regras de negocio (mantidas do original):</p>
 * <ul>
 *   <li>VIP com subtotal estritamente maior que R$ 100,00 recebe 10% de desconto;</li>
 *   <li>o acrescimo e calculado sobre o subtotal ja com desconto;</li>
 *   <li>PIX: sem acrescimo; CREDITO a vista (1x): 3%; CREDITO parcelado (&gt;1x): 8%.</li>
 * </ul>
 *
 * <p>Premissas adotadas na revisao (documentadas no README, secao 8):</p>
 * <ul>
 *   <li>entradas invalidas lancam {@link IllegalArgumentException} (fail-fast)
 *       em vez de serem ignoradas ou engolidas por um {@code catch} vazio;</li>
 *   <li>valores monetarios sao calculados em {@link BigDecimal} e arredondados
 *       para 2 casas (HALF_UP);</li>
 *   <li>parcelas validas: 1..{@value #MAX_PARCELAS} no credito e exatamente 1 no PIX;</li>
 *   <li>pedido cujo total final e zero nao e aprovado (retorna {@code false}).</li>
 * </ul>
 *
 * <p>A classe guarda estado mutavel e nao e thread-safe: use uma instancia por
 * thread ou sincronize externamente.</p>
 *
 * @author Mateus Coelho Cardoso - RA 250855
 */
public class ProcessadorPedidos {

    /** Formas de pagamento aceitas. [R07] substitui a String livre do original. */
    public enum FormaPagamento {
        PIX, CREDITO;

        /**
         * Converte o texto recebido na forma de pagamento correspondente.
         * Aceita maiusculas/minusculas e espacos nas pontas ("credito", " PIX ").
         *
         * @throws IllegalArgumentException se o texto for nulo, vazio ou desconhecido
         */
        public static FormaPagamento de(String valor) {
            if (valor == null || valor.isBlank()) {                     // [R01] null no switch
                throw new IllegalArgumentException("Forma de pagamento nao informada.");
            }
            String normalizado = valor.trim().toUpperCase(Locale.ROOT); // [R03] caixa/espacos
            for (FormaPagamento forma : values()) {
                if (forma.name().equals(normalizado)) {
                    return forma;
                }
            }
            throw new IllegalArgumentException(                         // [R02] default silencioso
                    "Forma de pagamento nao suportada: \"" + valor + "\".");
        }
    }

    // [R13] numeros "magicos" do original viraram constantes nomeadas.
    static final BigDecimal TAXA_CREDITO_A_VISTA = new BigDecimal("0.03");
    static final BigDecimal TAXA_CREDITO_PARCELADO = new BigDecimal("0.08");
    static final BigDecimal LIMITE_DESCONTO_VIP = new BigDecimal("100.00");
    static final BigDecimal FATOR_DESCONTO_VIP = new BigDecimal("0.90");
    static final int MAX_PARCELAS = 12;
    private static final int CASAS_DECIMAIS = 2;

    // [R10] dinheiro em BigDecimal em vez de double.
    private BigDecimal ultimoTotal = BigDecimal.ZERO.setScale(CASAS_DECIMAIS);
    private boolean aprovado;

    /**
     * Calcula o acrescimo da forma de pagamento sobre um subtotal.
     *
     * @param pagamento "PIX" ou "CREDITO" (sem diferenciar maiusculas/minusculas)
     * @param subtotal  valor base, finito e &gt;= 0
     * @param parcelas  1..{@value #MAX_PARCELAS} (PIX: somente 1)
     * @return acrescimo arredondado para 2 casas decimais
     * @throws IllegalArgumentException se algum parametro for invalido
     */
    public double calcularAcrescimo(String pagamento, double subtotal, int parcelas) {
        FormaPagamento forma = FormaPagamento.de(pagamento);
        validarParcelas(forma, parcelas);
        BigDecimal base = paraValorMonetario(subtotal, "subtotal");  // [R11] subtotal negativo
        return calcularAcrescimo(forma, base, parcelas).doubleValue();
    }

    /**
     * Processa um pedido.
     *
     * <p>O estado da chamada anterior e sempre descartado no inicio [R05]: se esta
     * chamada falhar, {@link #isAprovado()} e {@code false} e
     * {@link #getUltimoTotal()} e 0,00 — nunca o resultado de um pedido anterior.</p>
     *
     * @param precos    precos dos itens; nao nulo, nao vazio, cada um finito e &gt;= 0
     * @param pagamento "PIX" ou "CREDITO"
     * @param vip       se o cliente e VIP
     * @param parcelas  1..{@value #MAX_PARCELAS} (PIX: somente 1)
     * @return {@code true} se o pedido foi aprovado; {@code false} se o total e zero
     * @throws IllegalArgumentException se alguma entrada for invalida (o erro nao e
     *         mais engolido por um catch vazio [R06])
     */
    public boolean processar(double[] precos, String pagamento, boolean vip, int parcelas) {
        aprovado = false;                                             // [R05] sem vazamento de estado
        ultimoTotal = BigDecimal.ZERO.setScale(CASAS_DECIMAIS);

        FormaPagamento forma = FormaPagamento.de(pagamento);          // [R01][R02][R03]
        validarParcelas(forma, parcelas);                             // [R09]
        BigDecimal subtotal = somarPrecos(precos);                    // [R04][R08][R12][R14]

        if (vip && subtotal.compareTo(LIMITE_DESCONTO_VIP) > 0) {
            subtotal = arredondar(subtotal.multiply(FATOR_DESCONTO_VIP));
        }
        BigDecimal total = subtotal.add(calcularAcrescimo(forma, subtotal, parcelas));

        // [R15] o "if (total >= 0)" do original era sempre verdadeiro (ramo morto).
        // Aqui a decisao tem significado de negocio: pedido sem valor nao e aprovado.
        if (total.signum() <= 0) {
            return false;
        }
        ultimoTotal = total;
        aprovado = true;
        return true;
    }

    /** @return total do ultimo pedido processado; 0,00 se a ultima chamada falhou ou nao aprovou */
    public double getUltimoTotal() {
        return ultimoTotal.doubleValue();
    }

    /** @return o mesmo valor de {@link #getUltimoTotal()}, sem perda de precisao */
    public BigDecimal getUltimoTotalExato() {
        return ultimoTotal;
    }

    /** @return se a ultima chamada de {@link #processar} aprovou o pedido */
    public boolean isAprovado() {
        return aprovado;
    }

    // ------------------------------------------------------------------ apoio

    /** Regra de acrescimo; recebe dados ja validados. */
    private static BigDecimal calcularAcrescimo(FormaPagamento forma, BigDecimal subtotal, int parcelas) {
        switch (forma) {
            case PIX:
                return BigDecimal.ZERO.setScale(CASAS_DECIMAIS);
            case CREDITO:
                BigDecimal taxa = parcelas > 1 ? TAXA_CREDITO_PARCELADO : TAXA_CREDITO_A_VISTA;
                return arredondar(subtotal.multiply(taxa));
            default:
                // Inalcancavel hoje; protege contra uma forma nova sem regra definida.
                throw new IllegalStateException("Forma de pagamento sem regra de acrescimo: " + forma);
        }
    }

    /** [R09] Parcelas: no minimo 1, no maximo MAX_PARCELAS; PIX nao parcela. */
    private static void validarParcelas(FormaPagamento forma, int parcelas) {
        if (parcelas < 1) {
            throw new IllegalArgumentException("Numero de parcelas deve ser >= 1: " + parcelas + ".");
        }
        if (forma == FormaPagamento.PIX && parcelas != 1) {
            throw new IllegalArgumentException("PIX nao admite parcelamento: " + parcelas + " parcelas.");
        }
        if (parcelas > MAX_PARCELAS) {
            throw new IllegalArgumentException(
                    "Numero de parcelas acima do maximo (" + MAX_PARCELAS + "): " + parcelas + ".");
        }
    }

    /** [R04] null, [R12] pedido vazio, [R08] preco negativo e [R14] NaN/infinito sao rejeitados. */
    private static BigDecimal somarPrecos(double[] precos) {
        if (precos == null) {
            throw new IllegalArgumentException("Lista de precos nao informada (null).");
        }
        if (precos.length == 0) {
            throw new IllegalArgumentException("Pedido sem itens.");
        }
        BigDecimal soma = BigDecimal.ZERO;
        for (int i = 0; i < precos.length; i++) {
            soma = soma.add(paraValorMonetario(precos[i], "precos[" + i + "]"));
        }
        return arredondar(soma);
    }

    /** Converte um double recebido na API em BigDecimal, rejeitando valores invalidos. */
    private static BigDecimal paraValorMonetario(double valor, String campo) {
        if (Double.isNaN(valor) || Double.isInfinite(valor)) {
            throw new IllegalArgumentException(campo + " deve ser um numero finito: " + valor + ".");
        }
        if (valor < 0) {
            throw new IllegalArgumentException(campo + " nao pode ser negativo: " + valor + ".");
        }
        return BigDecimal.valueOf(valor);
    }

    private static BigDecimal arredondar(BigDecimal valor) {
        return valor.setScale(CASAS_DECIMAIS, RoundingMode.HALF_UP);
    }
}
