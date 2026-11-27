package com.example;



import java.io.*;
import java.util.Locale;
import java.util.Scanner;

public class SistemaAgro {

    static Scanner leitor = new Scanner(System.in).useLocale(Locale.US);

    static final String[] NOMES_DIAS = {
        "Segunda-feira", "Terça-feira", "Quarta-feira",
        "Quinta-feira", "Sexta-feira", "Sábado", "Domingo"
    };

    static double[] chuvasSemana = new double[7];
    static int[][] umidadeTalhoes = new int[4][4];
    static boolean chuvasCadastradas = false;
    static boolean talhoesCadastrados = false;
    static final String ARQUIVO_CHUVAS = "historico_chuvas.csv";
    static final String ARQUIVO_TALHOES = "mapa_umidade.csv";
    static final String ARQUIVO_RELATORIO = "relatorio_fazenda.txt";

    public static void main(String[] args) {
        exibirMenuPrincipal();
        leitor.close();
    }

    public static void exibirMenuPrincipal() {
        int opcaoEscolhida = -1;

        while (opcaoEscolhida != 0) {
            System.out.println("\n===== SISTEMA INTEGRADO DO AGRONEGÓCIO (AGROJAVA) =====");
            System.out.println("1) Cadastrar Dados (Chuvas da Semana e Umidade dos Talhões)");
            System.out.println("2) Exibir Mapa do Campo");
            System.out.println("3) Relatório de Alertas de Irrigação");
            System.out.println("4) Consultar Histórico de Chuvas");
            System.out.println("5) Identificar Semana Mais Chuvosa");
            System.out.println("6) Dashboard Climático");
            System.out.println("7) Relatório Gerencial da Fazenda");
            System.out.println("8) Exportar Relatório da Fazenda (.txt)");
            System.out.println("0) Sair");
            System.out.print("Escolha uma opção: ");

            if (leitor.hasNextInt()) {
                opcaoEscolhida = leitor.nextInt();
                leitor.nextLine();
            } else {
                leitor.nextLine();
                opcaoEscolhida = -1;
            }

            switch (opcaoEscolhida) {
                case 1:
                    cadastrarChuvasSemana();
                    cadastrarUmidadeTalhoes();
                    break;
                case 2:
                    exibirMapaCampo();
                    break;
                case 3:
                    exibirAlertasIrrigacao();
                    break;
                case 4:
                    exibirHistoricoChuvas();
                    break;
                case 5:
                    exibirSemanaMaisChuvosa();
                    break;
                case 6:
                    exibirDashboardClimatico();
                    break;
                case 7:
                    exibirRelatorioGerencial();
                    break;
                case 8:
                    exportarRelatorioGerencial();
                    break;
                case 0:
                    System.out.println("Encerrando o sistema AgroJava...");
                    break;
                default:
                    System.out.println("Opção inválida. Tente novamente.");
            }
        }
    }

   public static void cadastrarChuvasSemana() {
        System.out.println("\n--- CADASTRO DE CHUVAS DA SEMANA ---");
        System.out.print("Informe a data da semana (dd/MM/yyyy): ");
        String dataSemana = leitor.nextLine().trim();

        for (int dia = 0; dia < chuvasSemana.length; dia++) {
            System.out.print("Chuva de " + NOMES_DIAS[dia] + " (mm): ");
            chuvasSemana[dia] = leitor.nextDouble();
        }
        leitor.nextLine();

        chuvasCadastradas = true;

        double totalSemana = AnaliseAgro.calcularTotalChuvas(chuvasSemana);
        double mediaSemana = AnaliseAgro.calcularMediaChuvas(totalSemana, chuvasSemana.length);
        int indiceDiaMaisChuvoso = AnaliseAgro.buscarIndiceMaiorChuva(chuvasSemana);

        System.out.printf(Locale.US, "Média semanal de pluviosidade: %.1f mm%n", mediaSemana);
        System.out.printf(Locale.US, "Total acumulado na semana: %.1f mm%n", totalSemana);
        System.out.printf(Locale.US, "Dia com maior índice de chuva: %s (%.1f mm)%n",
                NOMES_DIAS[indiceDiaMaisChuvoso], chuvasSemana[indiceDiaMaisChuvoso]);

        salvarHistoricoChuvas(dataSemana, chuvasSemana, mediaSemana, totalSemana);
    }

    public static void salvarHistoricoChuvas(String dataSemana, double[] chuvas, double media, double total) {
        File arquivo = new File(ARQUIVO_CHUVAS);
        boolean arquivoJaExiste = arquivo.exists() && arquivo.length() > 0;

        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(arquivo, true))) {
            if (!arquivoJaExiste) {
                escritor.write("data,seg,ter,qua,qui,sex,sab,dom,media,total");
                escritor.newLine();
            }

            String linhaCsv = AnaliseAgro.montarLinhaCsvChuva(dataSemana, chuvas, media, total);
            escritor.write(linhaCsv);
            escritor.newLine();
            System.out.println("Histórico de chuvas salvo em " + ARQUIVO_CHUVAS);
        } catch (IOException erro) {
            System.out.println("Erro ao salvar histórico de chuvas: " + erro.getMessage());
        }
    }

    public static String[] lerLinhasHistoricoChuvas() {
        File arquivo = new File(ARQUIVO_CHUVAS);
        if (!arquivo.exists()) {
            return null;
        }

        int totalLinhas = 0;
        try (BufferedReader leitorContagem = new BufferedReader(new FileReader(arquivo))) {
            leitorContagem.readLine();
            String linha;
            while ((linha = leitorContagem.readLine()) != null) {
                if (!linha.trim().isEmpty()) {
                    totalLinhas++;
                }
            }
        } catch (IOException erro) {
            System.out.println("Erro ao ler histórico de chuvas: " + erro.getMessage());
            return null;
        }

        String[] linhasValidas = new String[totalLinhas];
        int indice = 0;

        try (BufferedReader leitorDados = new BufferedReader(new FileReader(arquivo))) {
            leitorDados.readLine();
            String linha;
            while ((linha = leitorDados.readLine()) != null) {
                if (!linha.trim().isEmpty()) {
                    linhasValidas[indice] = linha;
                    indice++;
                }
            }
        } catch (IOException erro) {
            System.out.println("Erro ao ler histórico de chuvas: " + erro.getMessage());
            return null;
        }

        return linhasValidas;
    }

    public static void exibirHistoricoChuvas() {
        System.out.println("\n===== HISTÓRICO DE CHUVAS =====");
        String[] registros = lerLinhasHistoricoChuvas();
        if (registros == null) {
            System.out.println("Nenhum histórico encontrado.");
            return;
        }
        if (registros.length == 0) {
            System.out.println("Nenhum registro cadastrado no arquivo.");
            return;
        }

        for (int i = 0; i < registros.length; i++) {
            String[] colunas = registros[i].split(",");
            if (colunas.length >= 10) {
                System.out.println("Semana: " + colunas[0]);
                System.out.println("Média: " + colunas[8] + " mm");
                System.out.println("Total: " + colunas[9] + " mm");
                System.out.println("-------------------------------");
            }
        }
    }

    public static void exibirSemanaMaisChuvosa() {
        System.out.println("\n===== SEMANA MAIS CHUVOSA =====");
        String[] registros = lerLinhasHistoricoChuvas();
        if (registros == null) {
            System.out.println("Nenhum histórico encontrado.");
            return;
        }

        String resumoSemana = AnaliseAgro.obterResumoSemanaMaisChuvosa(registros);
        System.out.println(resumoSemana);
    }

    public static void exibirDashboardClimatico() {
        System.out.println("\n===== DASHBOARD =====");
        String[] registros = lerLinhasHistoricoChuvas();
        if (registros == null) {
            System.out.println("Nenhum histórico encontrado.");
            return;
        }

        String resumoDashboard = AnaliseAgro.montarResumoDashboard(registros);
        System.out.println(resumoDashboard);
    }

    public static void cadastrarUmidadeTalhoes() {
        System.out.println("\n--- MAPEAMENTO DE UMIDADE DO SOLO (4x4) ---");
        for (int linha = 0; linha < umidadeTalhoes.length; linha++) {
            for (int coluna = 0; coluna < umidadeTalhoes[linha].length; coluna++) {
                String codigoTalhao = AnaliseAgro.gerarCodigoTalhao(linha, coluna);
                System.out.print("Informe a umidade (%) do talhão " + codigoTalhao + " [" + linha + "][" + coluna + "]: ");
                int umidade = leitor.nextInt();
                umidadeTalhoes[linha][coluna] = umidade;

                if (umidade < 30) {
                    System.out.println("ALERTA: O talhão " + codigoTalhao + " (" + umidade + "%) necessita de irrigação.");
                }
            }
        }
        leitor.nextLine();
        salvarMapaTalhoes();
        talhoesCadastrados = true;
    }

   public static boolean garantirDadosTalhoes() {
        if (talhoesCadastrados) {
            return true;
        }
        if (carregarMapaDoArquivo()) {
            return true;
        }
        System.out.println("Nenhum dado de talhões cadastrado. Use a opção 1 primeiro.");
        return false;
    }

    public static void exibirMapaCampo() {
        System.out.println("\n===== MAPA DO CAMPO (UMIDADE %) =====");
        if (!garantirDadosTalhoes()) {
            return;
        }

        System.out.println("      Col 1   Col 2   Col 3   Col 4");
        for (int linha = 0; linha < umidadeTalhoes.length; linha++) {
            char letraLinha = (char) ('A' + linha);
            System.out.print("[" + letraLinha + "] ");
            for (int coluna = 0; coluna < umidadeTalhoes[linha].length; coluna++) {
                System.out.printf("%6d%% ", umidadeTalhoes[linha][coluna]);
            }
            System.out.println();
        }
    }

    public static void exibirAlertasIrrigacao() {
        System.out.println("\n===== ALERTAS =====");
        if (!garantirDadosTalhoes()) {
            return;
        }

        String alertas = AnaliseAgro.montarListaAlertasIrrigacao(umidadeTalhoes);
        System.out.print(alertas);
    }

    public static void salvarMapaTalhoes() {
        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(ARQUIVO_TALHOES))) {
            escritor.write("talhao,umidade,status");
            escritor.newLine();

            for (int linha = 0; linha < umidadeTalhoes.length; linha++) {
                for (int coluna = 0; coluna < umidadeTalhoes[linha].length; coluna++) {
                    String codigoTalhao = AnaliseAgro.gerarCodigoTalhao(linha, coluna);
                    int umidade = umidadeTalhoes[linha][coluna];
                    String status = AnaliseAgro.classificarUmidade(umidade);
                    escritor.write(codigoTalhao + "," + umidade + "," + status);
                    escritor.newLine();
                }
            }
            System.out.println("Mapa de umidade salvo em " + ARQUIVO_TALHOES);
        } catch (IOException erro) {
            System.out.println("Erro ao salvar mapa de umidade: " + erro.getMessage());
        }
    }

    public static boolean carregarMapaDoArquivo() {
        File arquivo = new File(ARQUIVO_TALHOES);
        if (!arquivo.exists()) {
            return false;
        }

        try (BufferedReader leitorArquivo = new BufferedReader(new FileReader(arquivo))) {
            leitorArquivo.readLine();
            String linhaTexto;
            int totalLidos = 0;

            while ((linhaTexto = leitorArquivo.readLine()) != null && totalLidos < 16) {
                if (linhaTexto.trim().isEmpty()) {
                    continue;
                }
                String[] colunas = linhaTexto.split(",");
                if (colunas.length >= 2) {
                    int linhaMatriz = totalLidos / 4;
                    int colunaMatriz = totalLidos % 4;
                    umidadeTalhoes[linhaMatriz][colunaMatriz] = Integer.parseInt(colunas[1].trim());
                    totalLidos++;
                }
            }

            if (totalLidos == 16) {
                talhoesCadastrados = true;
                return true;
            }
        } catch (IOException | NumberFormatException erro) {
            return false;
        }
        return false;
    }

    public static void exibirRelatorioGerencial() {
        System.out.println();
        if (!garantirDadosTalhoes()) {
            return;
        }

        String textoRelatorio = AnaliseAgro.montarTextoRelatorioGerencial(umidadeTalhoes);
        System.out.print(textoRelatorio);
    }

    public static void exportarRelatorioGerencial() {
        if (!garantirDadosTalhoes()) {
            return;
        }

        String conteudo = AnaliseAgro.montarTextoRelatorioGerencial(umidadeTalhoes);
        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(ARQUIVO_RELATORIO))) {
            escritor.write(conteudo);
            System.out.println("Relatório exportado com sucesso para " + ARQUIVO_RELATORIO);
        } catch (IOException erro) {
            System.out.println("Erro ao exportar relatório: " + erro.getMessage());
        }
    }
}