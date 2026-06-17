# NutrInfo — Versão com Permissão Android

## Descrição
NutrInfo é um aplicativo Android que consulta informações nutricionais de produtos
alimentícios a partir do código de barras, usando a API pública Open Food Facts.
Nesta versão, o app evolui para permitir que o código de barras seja lido pela
câmera do dispositivo, além da digitação manual, usando a permissão CAMERA do
Android.

## Relação com a atividade anterior
Na atividade anterior, o app consultava um produto a partir do código de barras
**digitado manualmente** pelo usuário, exibindo nome, marca, quantidade,
Nutri-Score e ingredientes. Nesta versão foi adicionada uma nova forma de entrada:
o usuário pode **escanear o código de barras com a câmera**, e o app preenche o
campo e realiza a consulta automaticamente. Toda a funcionalidade anterior (digitar
o código e consultar a API) continua funcionando; o scanner é um atalho que se
soma a ela.

## API utilizada
- Nome da API: Open Food Facts
- Endpoint utilizado: `https://world.openfoodfacts.org/api/v2/product/{barcode}`
- Dados exibidos no app: nome do produto, marca, quantidade, Nutri-Score e
  ingredientes.

## Permissão Android utilizada
- Permissão escolhida: **CAMERA** (`android.permission.CAMERA`)
- Onde ela foi declarada no Manifest: no arquivo `AndroidManifest.xml`, junto às
  demais permissões.
- Por que essa permissão é necessária para o app: para acessar a câmera do
  dispositivo e ler o código de barras do produto diretamente, em vez de exigir
  digitação manual. O app controla a câmera por meio do CameraX e analisa a imagem
  com o ML Kit, o que torna a permissão CAMERA realmente necessária.
- Em qual momento do fluxo ela é solicitada ao usuário: quando o usuário toca em
  "Escanear código de barras" e a tela do scanner é aberta. Se a permissão ainda
  não tiver sido concedida, ela é solicitada nesse momento (runtime).

```xml
<uses-permission android:name="android.permission.CAMERA" />
```

## Fluxo da permissão
1. **A permissão já foi concedida:** ao abrir o scanner, o app verifica que a
   permissão CAMERA já existe e inicia a câmera diretamente.
2. **O usuário concede a permissão:** o sistema mostra o pedido; ao tocar em
   "Permitir", a câmera é iniciada e o app passa a procurar o código de barras.
3. **O usuário nega a permissão:** o app exibe uma mensagem explicando que a
   câmera não foi liberada e que o código pode ser digitado manualmente, e retorna
   à tela de consulta **sem travar**. A funcionalidade de digitação continua
   disponível normalmente.

## Funcionalidades
- Consumo de API pública (Open Food Facts)
- Validação de entrada (campo vazio)
- Funcionalidade com permissão Android (leitura do código de barras pela câmera)
- Tratamento de permissão concedida (inicia a câmera e lê o código)
- Tratamento de permissão negada (avisa o usuário e mantém a digitação manual)
- Exibição de feedback ao usuário (mensagens de erro, "não encontrado" e resultado)

## Tecnologias utilizadas
- Kotlin
- Android Studio
- XML
- Navegação entre Activities (Intent / Activity Result API)
- Volley (requisição HTTP à API)
- CameraX (controle da câmera)
- ML Kit Barcode Scanning (leitura do código de barras)
- Permissão Android: CAMERA

## Como executar o projeto
1. Clonar este repositório.
2. Abrir o projeto no Android Studio.
3. Aguardar a sincronização do Gradle.
4. Executar em emulador ou dispositivo físico.
5. Testar a funcionalidade de API digitando um código de barras (ex.: 3017624010701).
6. Testar a funcionalidade que solicita permissão tocando em "Escanear código de
   barras" e autorizando o uso da câmera.

> Observação sobre teste no emulador: para o scanner ler um código real, configure
> a câmera traseira do emulador como Webcam0 (no Device Manager) e aponte para o
> código de barras de um produto. Em dispositivo físico, basta apontar a câmera
> para o produto.

## Prints do aplicativo

### Tela inicial
![Tela Inicial](printsprograma/tela_inicial_programa.png)

### Tela de consulta
![Tela de Consulta](printsprograma/tela_consulta.png)

### Solicitação da permissão de câmera
![Permissão de câmera](printsprograma/permissao_camera.png)

### Permissão de câmera negada
![Permissão de câmera](printsprograma/permissao_negada.png)

### Scanner lendo o código de barras
![Scanner](printsprograma/tela_scanner.png)

### Resultado de uma consulta feita pelo scanner
![Resultado via scanner](printsprograma/resultado_scan.png)

## Autor
Igor Duarte de Oliveira Almeida