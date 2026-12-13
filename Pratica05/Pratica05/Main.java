import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public class Main {

    public static void main(String[] args) {
        Path csv = Path.of("produtos.csv");
        Path json = Path.of("produtos.json");

        try {
            List<Produto> produtos = Estoque.carregar(csv, new FormatoCsv());

            System.out.println("Produtos carregados de " + csv + ":");
            for (Produto p : produtos) {
                System.out.println("  " + p);
            }
            System.out.println(String.format(Locale.US,
                    "Valor total em estoque: R$ %.2f", Estoque.valorTotal(produtos)));

            Estoque.salvar(produtos, json, new FormatoJson());
            System.out.println();
            System.out.println("Arquivo " + json + " gerado.");

            List<Produto> doJson = Estoque.carregar(json, new FormatoJson());
            System.out.println(String.format(Locale.US,
                    "Valor total em estoque (lido do JSON): R$ %.2f", Estoque.valorTotal(doJson)));
        } catch (IOException | ArquivoInvalidoException e) {
            System.err.println("Erro: " + e.getMessage());
            System.exit(1);
        }
    }
}
