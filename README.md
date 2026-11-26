# Sistema de Controle de Empréstimos de Livros (Biblioteca UVA)

Trabalho da disciplina de Programação Orientada a Objetos (Universidade Veiga de Almeida).
Aluno: Marcos Paulo do Nascimento Correia (RA 1250208427).

## Como abrir no NetBeans
1. Menu **File > Open Project** e selecione a pasta `SistemaBiblioteca` (é um projeto Maven).
2. Os arquivos `.form` ficam ao lado dos `.java` em `src/main/java/biblioteca/telas`.
   Ao abrir um deles, a aba **Design** mostra a tela no editor visual.
3. Para executar: clique com o botão direito em `FrmPrincipal.java` > **Run File**
   (ou **Run Project**, a classe principal já está configurada no `pom.xml`).

## Como executar sem o NetBeans
- Dê dois cliques em `SistemaBiblioteca.jar` ou execute: `java -jar SistemaBiblioteca.jar`
- Requer Java 11 ou superior.

## Estrutura
- `biblioteca.modelo`  – classes de domínio: `Entidade` (abstrata), `Livro`, `Leitor`, `Emprestimo`, `TipoLeitor`
- `biblioteca.dados`   – banco de dados simulado: `Tabela<T>` e `BancoDados` (Singleton)
- `biblioteca.negocio` – regras de negócio: `ServicoBiblioteca`, `RegraNegocioException`
- `biblioteca.telas`   – interface gráfica Swing (`.java` + `.form`): `FrmPrincipal`, `FrmLivro`, `FrmLeitor`, `FrmEmprestimo`
- `biblioteca.util`    – formatação de datas, moeda e números
