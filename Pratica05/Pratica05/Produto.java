import java.util.Locale;
import java.util.Objects;

public class Produto {

    private final String codigo;
    private final String nome;
    private final double preco;
    private final int quantidade;

    public Produto(String codigo, String nome, double preco, int quantidade) {
        this.codigo = codigo;
        this.nome = nome;
        this.preco = preco;
        this.quantidade = quantidade;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public double getPreco() {
        return preco;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public double valorEmEstoque() {
        return preco * quantidade;
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s - %s | R$ %.2f | qtd: %d",
                codigo, nome, preco, quantidade);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Produto)) {
            return false;
        }
        Produto outro = (Produto) o;
        return quantidade == outro.quantidade
                && Double.compare(preco, outro.preco) == 0
                && Objects.equals(codigo, outro.codigo)
                && Objects.equals(nome, outro.nome);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo, nome, preco, quantidade);
    }
}
