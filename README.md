# Minha Wishlist

Aplicativo Android desenvolvido em **Kotlin** e **Jetpack Compose** para gerenciar uma lista de desejos pessoal, com persistência local, conversão de preço em dólar em tempo real e captura de fotos dos produtos.

## Funcionalidades
- **Gerenciamento de Desejos:** cadastro de itens com nome, preço e link da loja, validação de campos, marcação de itens comprados e exclusão.
- **Persistência Local (Room):** armazenamento dos desejos em banco de dados SQLite local, mantendo os dados salvos ao fechar o app.
- **Cotação em Dólar (Retrofit):** consulta à API de câmbio para exibir a estimativa de preço em dólar (USD) na tela de detalhes, com tratamento de erro para falta de conexão.
- **Câmera Integrada:** captura e salvamento local de fotos para cada item da lista.
- **Perfil e Modo Escuro (DataStore):** exibição de estatísticas (desejos e comprados) e alternância de tema claro/escuro salva nas preferências do aparelho.

## Tecnologias Utilizadas
- **Linguagem:** Kotlin
- **Interface:** Jetpack Compose e Material 3
- **Banco de Dados:** Room + KSP
- **Rede / API:** Retrofit + Gson
- **Preferências:** Jetpack DataStore
- **Navegação:** Navigation Compose

## Como Executar
1. Clone este repositório:
   ```bash
   git clone https://github.com/swyangel/projetoAndroidWishlist.git
2. Abra o projeto no **Android Studio**.
3. Aguarde a sincronização do Gradle e clique em **Run** (ou instale o `app-release.apk` gerado no emulador ou dispositivo Android).

## Autoria
Desenvolvido por **Bruna Warnk** ([@swyangel](https://github.com/swyangel)).