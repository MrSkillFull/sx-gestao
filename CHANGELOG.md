# Changelog - SX Gestão

Todas as alterações notáveis deste projeto serão documentadas neste arquivo.
O formato é baseado em [Keep a Changelog](https://keepachangelog.com/pt-BR/1.0.0/).
Este projeto adere ao versionamento semântico [SemVer](https://semver.org/lang/pt-BR/).

---

## [2.0.1]

### Adicionado
- **Tema Claro e Laranja:** Nova opção de aparência "Claro e laranja" com fundo neutro claro, alto contraste e adaptação automática das cores dos badges de status, mantendo os temas existentes.
- **Extrato Semanal na Comissão:** Exibição da produção na semana e lista dos atendimentos válidos do barbeiro diretamente na tela de comissão semanal, com acesso rápido ao detalhe de cada registro.
- **Produção na Tela Inicial:** Exibição da produção semanal individual nos cards dos barbeiros e card semanal com a produção do proprietário (taxa 0%).
- **Filtros e Agrupamento no Histórico:** Filtros rápidos por período (`Todos`, `Hoje`, `Esta semana`), alternância para ocultar cancelados, filtro por barbeiro e agrupamento diário (`Hoje`, `Ontem`, data) com subtotal do dia.
- **Reativação e Descarte em Cadastros:** Ordenação de ativos acima dos inativos em seção retrátil, botão para reativar cadastros inativos e diálogo de confirmação ao descartar alterações não salvas.
- **Backup Datado e Versão do App:** Sugestão automática de nome com data ao exportar backup (`sx-gestao-backup-AAAA-MM-DD.json`) e exibição discreta da versão instalada em Configurações.

### Alterado
- **Formulário de Atendimento Ágil:** Seleção em 1 toque por chips para barbeiros (com pré-seleção automática quando há apenas um ativo), serviços ativos e forma de pagamento única em grade 2×2; ícones de calendário e relógio integrados aos campos; desconto por item recolhido por padrão; rodapé fixo com total líquido e botão de envio; e rolagem automática até o primeiro campo com erro.
- **Cabeçalho e Painel Inicial:** `SXGestaoTopBar` mais compacta nas abas e telas internas, cabeçalho inicial reduzido e grade 2×2 para `Recebimentos por forma`.
- **Detalhe de Atendimento:** Banner de somente leitura (`Cancelado · somente leitura`) para atendimentos cancelados e botões de ação mais enxutos.
- **Feedbacks Padronizados:** Exibição consistente das confirmações e avisos via `SnackbarHost` integrado ao `Scaffold` principal.

---

## [2.0.0]

### Adicionado
- **Tema do Sistema:** Opção "Tema do sistema (padrão do aparelho)" nas configurações de aparência do aplicativo, adequando-se automaticamente ao modo claro/escuro do dispositivo.
- **Acessibilidade - Tamanho da Fonte:** Opção de ajuste do tamanho da fonte (Padrão 100%, Ampliada 115%, Grande 130%) nas configurações, aplicando dimensionamento dinâmico em toda a interface em conformidade com as diretrizes do Material 3.
- **Detecção de APK Existente:** Verificação prévia ao tentar baixar uma atualização de versão pelo GitHub. Se o arquivo da release já estiver salvo na pasta de downloads ou cache, o download é pulado e o instalador abre diretamente.
- **Documentação de Changelog:** Criação e manutenção do registro de alterações do projeto.

### Alterado
- **Comissões Semanais:** Remoção do barbeiro proprietário da lista de comissões semanais na tela inicial, visto que proprietários não recebem comissão (taxa fixa 0%).
- **Formulário de Cadastro Adaptativo:** O campo de nome do cadastro agora se molda dinamicamente como "Nome do barbeiro" ou "Nome do serviço", com exemplos e textos explicativos contextuais para cada situação.
- **Textos Auxiliares e UX:** Inclusão e aprimoramento dos textos de ajuda (`supportingText`) em todos os formulários de entrada de dados (data efetiva, hora efetiva, valores decimais, itens e pagamentos).

---

## [1.1.2] - 2024-03

### Corrigido
- Ajuste no diálogo de atualização para resolver inconsistências visuais ao fechar ou rebaixar atualizações.

---

## [1.1.1] - 2024-03

### Alterado
- Validações e ajustes no fluxo de download e instalação de APKs de atualização.

---

## [1.1.0] - 2024-03

### Adicionado
- Sistema de verificação e atualização automática de versões através da API de Releases do repositório remoto no GitHub.
- Logo oficial do estabelecimento Seu Xico integrado ao cabeçalho e marca do aplicativo.

---

## [1.0.1] - 2024-02

### Corrigido
- Correção no ciclo de inicialização do aplicativo em determinados aparelhos e resoluções.

---

## [1.0.0] - 2024-02

### Adicionado
- Versão inicial do MVP offline do SX Gestão.
- Sistema de cadastro de barbeiros e serviços prestados.
- Registro, edição, detalhamento e histórico de atendimentos com pagamentos únicos ou divididos (Pix, Dinheiro, Débito, Crédito).
- Apuração semanal de comissões por barbeiro com confirmação e histórico.
- Sistema de backup e restauração de dados em formato JSON através da Storage Access Framework (SAF) do Android.
- Suporte inicial a temas visuais (Preto e Laranja / Laranja e Preto).


[2.0.1]: https://github.com/MrSkillFull/sx-gestao/compare/v2.0.0...2.0.1
[2.0.0]: https://github.com/MrSkillFull/sx-gestao/compare/v1.1.2...v2.0.0
[1.1.2]: https://github.com/MrSkillFull/sx-gestao/compare/v1.1.1...v1.1.2
[1.1.1]: https://github.com/MrSkillFull/sx-gestao/compare/v1.1.0...v1.1.1
[1.1.0]: https://github.com/MrSkillFull/sx-gestao/compare/v1.0.1...v1.1.0
[1.0.1]: https://github.com/MrSkillFull/sx-gestao/compare/v1.0.0...v1.0.1
[1.0.0]: https://github.com/MrSkillFull/sx-gestao/releases/tag/v1.0.0