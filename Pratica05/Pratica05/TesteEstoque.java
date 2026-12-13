import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

public class TesteEstoque {

    public static void main(String[] args) throws Exception {
        boolean assertivasAtivas = false;
        assert assertivasAtivas = true;
        if (!assertivasAtivas) {
            System.err.println("Assertivas desativadas. Execute com: java -ea TesteEstoque");
            System.exit(1);
        }

        testeIdaEVolta(new FormatoCsv(), ".csv");
        testeIdaEVolta(new FormatoJson(), ".json");
        testeArquivoInexistente();
        testeCsvComPrecoInvalido();
        testeCsvMalFormado();
        testeJsonIncompleto();
        testeJsonMalFormado();
        testeValorTotal();

        System.out.println("Todos os testes passaram.");
    }

    private static List<Produto> listaExemplo() {
        return Arrays.asList(
                new Produto("P001", "Caderno 10 materias", 24.90, 40),
                new Produto("P002", "Caneta, azul \"fina\"", 2.50, 300),
                new Produto("P003", "Régua 30cm", 149.00, 12));
    }

    private static void testeIdaEVolta(Formato formato, String sufixo) throws Exception {
        Path temp = Files.createTempFile("estoque", sufixo);
        try {
            List<Produto> original = listaExemplo();
            Estoque.salvar(original, temp, formato);
            List<Produto> lida = Estoque.carregar(temp, formato);
            assert original.equals(lida) : "Ida e volta " + sufixo + " devolveu lista diferente: " + lida;

            Estoque.salvar(Arrays.asList(), temp, formato);
            assert Estoque.carregar(temp, formato).isEmpty() : "Lista vazia " + sufixo + " deveria voltar vazia";
        } finally {
            Files.deleteIfExists(temp);
        }
        System.out.println("OK  ida e volta " + sufixo);
    }

    private static void testeArquivoInexistente() throws Exception {
        Path inexistente = Path.of("arquivo_que_nao_existe.csv");
        try {
            Estoque.carregar(inexistente, new FormatoCsv());
            assert false : "Deveria lancar NoSuchFileException";
        } catch (NoSuchFileException e) {
            System.out.println("OK  arquivo inexistente");
        }
    }

    private static void testeCsvComPrecoInvalido() throws Exception {
        esperarInvalido(new FormatoCsv(), ".csv",
                "codigo,nome,preco,quantidade\nP001,Caderno,abc,10\n");
        esperarInvalido(new FormatoCsv(), ".csv",
                "codigo,nome,preco,quantidade\nP001,Caderno,-5.00,10\n");
        System.out.println("OK  CSV com preco invalido");
    }

    private static void testeCsvMalFormado() throws Exception {
        esperarInvalido(new FormatoCsv(), ".csv", "");
        esperarInvalido(new FormatoCsv(), ".csv", "P001,Caderno,24.90,10\n");
        esperarInvalido(new FormatoCsv(), ".csv", "codigo,nome,preco,quantidade\nP001,Caderno,24.90\n");
        esperarInvalido(new FormatoCsv(), ".csv", "codigo,nome,preco,quantidade\nP001,Caderno,24.90,dez\n");
        System.out.println("OK  CSV mal formado");
    }

    private static void testeJsonIncompleto() throws Exception {
        esperarInvalido(new FormatoJson(), ".json", "");
        esperarInvalido(new FormatoJson(), ".json", "[");
        esperarInvalido(new FormatoJson(), ".json",
                "[{\"codigo\": \"P001\", \"nome\": \"Caderno\", \"preco\": 24.90");
        esperarInvalido(new FormatoJson(), ".json",
                "[{\"codigo\": \"P001\", \"nome\": \"Caderno\", \"preco\": 24.90, \"quantidade\": 40}");
        System.out.println("OK  JSON incompleto");
    }

    private static void testeJsonMalFormado() throws Exception {
        esperarInvalido(new FormatoJson(), ".json", "[{\"codigo\": \"P001\"}]");
        esperarInvalido(new FormatoJson(), ".json",
                "[{\"codigo\": \"P001\", \"nome\": \"Caderno\", \"preco\": \"abc\", \"quantidade\": 40}]");
        esperarInvalido(new FormatoJson(), ".json",
                "[{\"codigo\": \"P001\", \"nome\": \"Caderno\", \"preco\": 24.90, \"quantidade\": 4.5}]");
        esperarInvalido(new FormatoJson(), ".json", "{\"codigo\": \"P001\"}");
        System.out.println("OK  JSON mal formado");
    }

    private static void testeValorTotal() {
        double total = Estoque.valorTotal(Arrays.asList(
                new Produto("P001", "Caderno 10 materias", 24.90, 40),
                new Produto("P002", "Caneta azul", 2.50, 300),
                new Produto("P003", "Mochila escolar", 149.00, 12),
                new Produto("P004", "Calculadora cientifica", 89.90, 8),
                new Produto("P005", "Marca-texto amarelo", 4.75, 120)));
        assert Math.abs(total - 4823.20) < 0.005 : "Valor total esperado 4823.20, obtido " + total;
        System.out.println("OK  valor total");
    }

    private static void esperarInvalido(Formato formato, String sufixo, String conteudo) throws IOException {
        Path temp = Files.createTempFile("estoque", sufixo);
        try {
            Files.writeString(temp, conteudo);
            try {
                Estoque.carregar(temp, formato);
                assert false : "Deveria lancar ArquivoInvalidoException para: " + conteudo;
            } catch (ArquivoInvalidoException e) {
                return;
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
