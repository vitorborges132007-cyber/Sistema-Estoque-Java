import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Estoque {

    public static void salvar(List<Produto> produtos, Path arquivo, Formato formato) throws IOException {
        Files.writeString(arquivo, formato.serializar(produtos));
    }

    public static List<Produto> carregar(Path arquivo, Formato formato)
            throws IOException, ArquivoInvalidoException {
        return formato.desserializar(Files.readString(arquivo));
    }

    public static double valorTotal(List<Produto> produtos) {
        double total = 0;
        for (Produto p : produtos) {
            total += p.valorEmEstoque();
        }
        return total;
    }
}
