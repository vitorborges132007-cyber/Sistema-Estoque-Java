import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class FormatoJson implements Formato {

    @Override
    public String serializar(List<Produto> produtos) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < produtos.size(); i++) {
            Produto p = produtos.get(i);
            sb.append(i == 0 ? "\n" : ",\n");
            sb.append("  {\"codigo\": ").append(texto(p.getCodigo()))
              .append(", \"nome\": ").append(texto(p.getNome()))
              .append(", \"preco\": ").append(String.format(Locale.US, "%.2f", p.getPreco()))
              .append(", \"quantidade\": ").append(p.getQuantidade())
              .append('}');
        }
        sb.append(produtos.isEmpty() ? "]\n" : "\n]\n");
        return sb.toString();
    }

    @Override
    public List<Produto> desserializar(String conteudo) throws ArquivoInvalidoException {
        return new Leitor(conteudo).lerLista();
    }

    private static String texto(String valor) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < valor.length(); i++) {
            char c = valor.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.append('"').toString();
    }

    private static class Leitor {

        private final String s;
        private int i = 0;

        Leitor(String s) {
            this.s = s;
        }

        List<Produto> lerLista() throws ArquivoInvalidoException {
            List<Produto> produtos = new ArrayList<>();
            espacos();
            esperar('[');
            espacos();
            if (olhar() == ']') {
                i++;
            } else {
                while (true) {
                    produtos.add(lerProduto());
                    espacos();
                    char c = consumir();
                    if (c == ']') {
                        break;
                    }
                    if (c != ',') {
                        throw erro("esperado ',' ou ']'");
                    }
                }
            }
            espacos();
            if (i < s.length()) {
                throw erro("conteudo apos o fim do JSON");
            }
            return produtos;
        }

        private Produto lerProduto() throws ArquivoInvalidoException {
            Map<String, Object> campos = new HashMap<>();
            espacos();
            esperar('{');
            espacos();
            if (olhar() == '}') {
                i++;
            } else {
                while (true) {
                    espacos();
                    String chave = lerTexto();
                    espacos();
                    esperar(':');
                    espacos();
                    Object valor = lerValor();
                    if (campos.put(chave, valor) != null) {
                        throw erro("chave repetida '" + chave + "'");
                    }
                    espacos();
                    char c = consumir();
                    if (c == '}') {
                        break;
                    }
                    if (c != ',') {
                        throw erro("esperado ',' ou '}'");
                    }
                }
            }
            return montar(campos);
        }

        private Produto montar(Map<String, Object> campos) throws ArquivoInvalidoException {
            Object codigo = campos.get("codigo");
            Object nome = campos.get("nome");
            Object preco = campos.get("preco");
            Object quantidade = campos.get("quantidade");

            if (!(codigo instanceof String) || !(nome instanceof String)
                    || !(preco instanceof BigDecimal) || !(quantidade instanceof BigDecimal)) {
                throw new ArquivoInvalidoException(
                        "JSON com produto sem codigo, nome, preco ou quantidade (ou com tipo errado)");
            }

            int qtd;
            try {
                qtd = ((BigDecimal) quantidade).intValueExact();
            } catch (ArithmeticException e) {
                throw new ArquivoInvalidoException("JSON com quantidade que nao e inteira valida", e);
            }
            double valorPreco = ((BigDecimal) preco).doubleValue();

            if (((String) codigo).trim().isEmpty() || ((String) nome).trim().isEmpty()) {
                throw new ArquivoInvalidoException("JSON com codigo ou nome vazio");
            }
            if (valorPreco < 0 || qtd < 0) {
                throw new ArquivoInvalidoException("JSON com preco ou quantidade negativos");
            }
            return new Produto((String) codigo, (String) nome, valorPreco, qtd);
        }

        private Object lerValor() throws ArquivoInvalidoException {
            char c = olhar();
            if (c == '"') {
                return lerTexto();
            }
            if (c == '-' || (c >= '0' && c <= '9')) {
                return lerNumero();
            }
            throw erro("valor inesperado '" + c + "'");
        }

        private BigDecimal lerNumero() throws ArquivoInvalidoException {
            int inicio = i;
            while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) {
                i++;
            }
            String numero = s.substring(inicio, i);
            if (!numero.matches("-?(0|[1-9]\\d*)(\\.\\d+)?([eE][+-]?\\d+)?")) {
                throw erro("numero invalido '" + numero + "'");
            }
            return new BigDecimal(numero);
        }

        private String lerTexto() throws ArquivoInvalidoException {
            esperar('"');
            StringBuilder sb = new StringBuilder();
            while (true) {
                char c = consumir();
                if (c == '"') {
                    return sb.toString();
                }
                if (c == '\\') {
                    char e = consumir();
                    switch (e) {
                        case '"':
                            sb.append('"');
                            break;
                        case '\\':
                            sb.append('\\');
                            break;
                        case '/':
                            sb.append('/');
                            break;
                        case 'b':
                            sb.append('\b');
                            break;
                        case 'f':
                            sb.append('\f');
                            break;
                        case 'n':
                            sb.append('\n');
                            break;
                        case 'r':
                            sb.append('\r');
                            break;
                        case 't':
                            sb.append('\t');
                            break;
                        case 'u':
                            if (i + 4 > s.length()) {
                                throw erro("JSON incompleto");
                            }
                            try {
                                sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                            } catch (NumberFormatException ex) {
                                throw erro("sequencia \\u invalida");
                            }
                            i += 4;
                            break;
                        default:
                            throw erro("escape invalido '\\" + e + "'");
                    }
                } else if (c < 0x20) {
                    throw erro("caractere de controle dentro de texto");
                } else {
                    sb.append(c);
                }
            }
        }

        private void espacos() {
            while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
                i++;
            }
        }

        private char olhar() throws ArquivoInvalidoException {
            if (i >= s.length()) {
                throw erro("JSON incompleto");
            }
            return s.charAt(i);
        }

        private char consumir() throws ArquivoInvalidoException {
            char c = olhar();
            i++;
            return c;
        }

        private void esperar(char esperado) throws ArquivoInvalidoException {
            char c = consumir();
            if (c != esperado) {
                throw erro("esperado '" + esperado + "' mas encontrado '" + c + "'");
            }
        }

        private ArquivoInvalidoException erro(String mensagem) {
            return new ArquivoInvalidoException("JSON invalido na posicao " + i + ": " + mensagem);
        }
    }
}
