import java.sql.*;
import java.util.Scanner;

public class Main{

    public static void livros(Connection conn) throws SQLException {
        String sql= "CREATE TABLE IF NOT EXISTS livros(" +
                "id SERIAL PRIMARY KEY, " +
                "titulo TEXT NOT NULL, " +
                "autor TEXT NOT NULL, " +
                "ano INTEGER NOT NULL, "+
                "disponivel INTEGER NOT NULL )";
        //Criar  objeto de instrução sql
        Statement stmt = conn.createStatement();
        stmt.execute(sql); // executa comando SQL
        stmt.close();// fecha instrucao SQL
    }

    public static void cadastrar(Connection conn, Scanner sc) throws SQLException {
        System.out.println("Informe o titulo do livro do produto");
        String titulo = sc.nextLine();
        System.out.println("Informe o autor do livro");
        String autor = sc.nextLine();
        System.out.println("Informe o ano de publicação do livro");
        int ano = sc.nextInt();

        // cria SQL
        String sql = "INSERT INTO livros (titulo, autor, ano, disponivel) values (?, ?, ?,1)";
        // prepara uma instrução SQL
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, titulo); // define o titulo do livro
        ps.setString(2, autor); // define o autor do livro
        ps.setInt(3, ano); // define o ano de publicação do livro
        ps.executeUpdate(); // executa o SQL
        System.out.println("Livro inserido com sucesso");
        ps.close();
    }
    public static void consulta(Connection conn)throws SQLException {
        //cria comando sql
        String sql = "SELECT * FROM livros ORDER BY titulo";
        Statement stmt = conn.createStatement();
        // executa a consulta no banco e armazena o resultado em rs
        ResultSet rs = stmt.executeQuery(sql);
        while (rs.next()) {
            //recupera o valor de cada coluna
            //estao ligados os aos nomes de quando a tabela foi criada
            int id = rs.getInt("id");
            String titulo = rs.getString("titulo");
            String autor = rs.getString("autor");
            int ano = rs.getInt("ano");
            //mostra o registro de consulta
            int disponivel = rs.getInt("disponivel");

            String status;

            if (disponivel == 1) {
                status = "DISPONIVEL";
            } else {
                status = "EMPRESTADO";
            }

            System.out.printf("[%d] %s - %s (%d) - %s%n",
                    id, titulo, autor, ano, status);
        }
        rs.close();
        stmt.close();
    }

    public static void remove(Connection conn, Scanner sc) throws SQLException{

        System.out.println("Informe id do livro");
        int id = sc.nextInt();
        String sql = "DELETE FROM livros WHERE id = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, id);
        int linhasAfetadas = ps.executeUpdate();
        ps.close();
        if (linhasAfetadas > 0){
            System.out.println("Livro removido");
        }
        else System.out.println("ID não encontrado");
    }

    // Emprestar livro
    public static void emprestar(Connection conn, Scanner sc) throws SQLException {

        System.out.println("Informe o ID do livro:");
        int id = sc.nextInt();
        sc.nextLine();

        String sql = "UPDATE livros SET disponivel = 0 WHERE id = ?";

        PreparedStatement ps = conn.prepareStatement(sql);

        ps.setInt(1, id);

        int linhasAfetadas = ps.executeUpdate();

        if (linhasAfetadas > 0) {
            System.out.println("Livro emprestado!");
        } else {
            System.out.println("ID não encontrado.");
        }
        ps.close();

    }

    // Devolver livro
    public static void devolver(Connection conn, Scanner sc) throws SQLException {

        System.out.println("Informe o ID do livro:");
        int id = sc.nextInt();
        sc.nextLine();

        String sql = "UPDATE livros SET disponivel = 1 WHERE id = ?";

        PreparedStatement ps = conn.prepareStatement(sql);

        ps.setInt(1, id);

        int linhasAfetadas = ps.executeUpdate();

        if (linhasAfetadas > 0) {
            System.out.println("Livro devolvido!");
        } else {
            System.out.println("ID não encontrado.");
        }

        ps.close();
    }
    public static void exibirMenu(Connection conn, Scanner sc ) {

        System.out.println("\n=== Biblioteca ===");
        System.out.println("1. Listar livros");
        System.out.println("2. Cadastrar livro");
        System.out.println("3. Emprestar livro");
        System.out.println("4. Devolver livro");
        System.out.println("5. Remover livro");
        System.out.println("0. Sair");
        System.out.print("Opção: ");
    }


    public static void processarOpcao(Connection conn, Scanner sc, int opcao)
            throws SQLException {
        switch (opcao) {
            case 1:
                consulta(conn);
                break;

            case 2:
                cadastrar(conn, sc);
                break;

            case 3:
                emprestar(conn, sc);
                break;

            case 4:
                devolver(conn, sc);
                break;

            case 5:
                remove(conn, sc);
                break;

            case 0:
                System.out.println("Encerrando...");
                break;

            default:
                System.out.println("Opção inválida");
        }
    }

        public static void main(String[] args){
            String url = "jdbc:postgresql://localhost:5432/biblioteca";
            try { // tenta se conectar no banco de dados
                Connection conn = DriverManager.getConnection(
                        url, "postgres", "bungas");
                System.out.println("Conexão com sucesso");
                // cria a tabela livros
                livros(conn);
                Scanner sc = new Scanner(System.in);
                int opcao = 1;
                do{
                    exibirMenu(conn,sc );
                    opcao = sc.nextInt();
                    sc.nextLine();
                    processarOpcao(conn, sc, opcao);
                }
                while (opcao != 0);
                conn.close();
                sc.close();
            }
            catch (SQLException e){ // caso dê erro, desvia pra cá
                System.out.println("Erro ao conectar com o banco " + e.getMessage());
            }
        }
    }
