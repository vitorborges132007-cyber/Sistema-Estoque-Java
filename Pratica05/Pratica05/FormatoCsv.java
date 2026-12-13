import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class FormatoCsv implements Formato {

    private static final List<String> CABECALHO =
            Arrays.asList("codigo", "nome", "preco", "quantidade");

    @Override
    public String serializar(List<Produto> produtos) {
        StringBuilder sb = new StringBuilder(String.join(",", CABECALHO)).append('\n');
        for (Produto p : produtos) {
            sb.append(escapar(p.getCodigo())).append(',')
              .append(escapar(p.getNome())).append(',')
              .append(String.format(Locale.US, "%.2f", p.getPreco())).append(',')
              .append(p.getQuantidade()).append('\n');
        }
        return sb.toString();
    }

    @Override
    public List<Produto> desserializar(String conteudo) throws ArquivoInvalidoException {
        List<List<String>> registros = lerRegistros(conteudo);

        if (registros.isEmpty() || !cabecalhoValido(registros.get(0))) {
            throw new ArquivoInvalidoException("CSV sem cabecalho valido (" + String.join(",", CABECALHO) + ")");
        }

        List<Produto> produtos = new ArrayList<>();
        for (int i = 1; i < registros.size(); i++) {
            List<String> campos = registros.get(i);
            if (campos.size() != CABECALHO.size()) {
                throw new ArquivoInvalidoException("Registro " + i + " do CSV deve ter "
                        + CABECALHO.size() + " campos, mas tem " + campos.size());
            }

            String codigo = campos.get(0);
            String nome = campos.get(1);
            String preco = campos.get(2).trim();
            String quantidade = campos.get(3).trim();

            if (codigo.trim().isEmpty() || nome.trim().isEmpty()) {
                throw new ArquivoInvalidoException("Registro " + i + " do CSV com codigo ou nome vazio");
            }
            if (!preco.matches("\\d+(\\.\\d+)?")) {
                throw new ArquivoInvalidoException("Registro " + i + " do CSV com preco invalido: '" + preco + "'");
            }
            if (!quantidade.matches("\\d+")) {
                throw new ArquivoInvalidoException("Registro " + i + " do CSV com quantidade invalida: '" + quantidade + "'");
            }

            try {
                produtos.add(new Produto(codigo, nome, Double.parseDouble(preco), Integer.parseInt(quantidade)));
            } catch (NumberFormatException e) {
                throw new ArquivoInvalidoException("Registro " + i + " do CSV com numero fora do limite", e);
            }
        }
        return produtos;
    }

    private boolean cabecalhoValido(List<String> campos) {
        if (campos.size() != CABECALHO.size()) {
            return false;
        }
        for (int i = 0; i < CABECALHO.size(); i++) {
            if (!campos.get(i).trim().equals(CABECALHO.get(i))) {
                return false;
            }
        }
        return true;
    }

    private String escapar(String valor) {
        if (valor.contains(",") || valor.contains("\"") || valor.contains("\n") || valor.contains("\r")) {
            return "\"" + valor.replace("\"", "\"\"") + "\"";
        }
        return valor;
    }

    private List<List<String>> lerRegistros(String conteudo) throws ArquivoInvalidoException {
        List<List<String>> registros = new ArrayList<>();
        List<String> campos = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean entreAspas = false;

        for (int i = 0; i < conteudo.length(); i++) {
            char c = conteudo.charAt(i);
            if (entreAspas) {
                if (c == '"') {
                    if (i + 1 < conteudo.length() && conteudo.charAt(i + 1) == '"') {
                        campo.append('"');
                        i++;
                    } else {
                        entreAspas = false;
                    }
                } else {
                    campo.append(c);
                }
            } else if (c == '"' && campo.length() == 0) {
                entreAspas = true;
            } else if (c == ',') {
                campos.add(campo.toString());
                campo.setLength(0);
            } else if (c == '\n' || c == '\r') {
                if (c == '\r' && i + 1 < conteudo.length() && conteudo.charAt(i + 1) == '\n') {
                    i++;
                }
                campos.add(campo.toString());
                campo.setLength(0);
                adicionarSeNaoVazio(registros, campos);
                campos = new ArrayList<>();
            } else {
                campo.append(c);
            }
        }

        if (entreAspas) {
            throw new ArquivoInvalidoException("CSV com aspas nao fechadas");
        }
        if (campo.length() > 0 || !campos.isEmpty()) {
            campos.add(campo.toString());
            adicionarSeNaoVazio(registros, campos);
        }
        return registros;
    }

    private void adicionarSeNaoVazio(List<List<String>> registros, List<String> campos) {
        if (campos.size() == 1 && campos.get(0).trim().isEmpty()) {
            return;
        }
        registros.add(campos);
    }
}
