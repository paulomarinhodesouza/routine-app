# Routine — App de Rotina (Spring Boot + Bootstrap)

Aplicativo web de rotina em Java Spring Boot com front-end Bootstrap 5, em visual
moderno e limpo estilo Apple (cards arredondados, sombras suaves, tipografia Inter,
modo claro/escuro automático) e totalmente responsivo para mobile e desktop.

Até aqui, o app permite **criar tarefas** (título, descrição opcional e
prazo opcional), **concluir/reabrir tarefas** pelo botão circular ao lado
de cada item e **editar tarefas** (título, descrição e prazo) pelo botão
de lápis, que abre um modal. As tarefas criadas aparecem na lista abaixo do
formulário, com selo de prazo quando há período.

Com as notificações ativadas, o Routine avisa na **área de notificações do
Windows** (banner + Centro de Notificações) no horário de início e no de
término do prazo de uma tarefa pendente.

## Pré-requisitos

- **JDK 21** (o PC só tinha JRE 8, então foi baixado um JDK 21 portátil em `.tools\` — sem instalação)
- **Maven 3.9.9** (também portátil em `.tools\maven\`)

> As pastas `.tools\jdk\` e `.tools\maven\` são apenas para rodar o projeto aqui.
> Para rodar em outro PC, basta ter JDK 21 + Maven instalados e usar `mvn spring-boot:run`.

## Como rodar

### Opção 1 — jar já compilado (mais simples)

```powershell
& "C:\Users\paulom\Projeto-Claude\.tools\jdk\jdk-21.0.13.1+2\bin\java.exe" -jar C:\Users\paulom\Projeto-Claude\target\routine-app-1.0.0.jar
```

Abra **http://localhost:8080** no navegador.

### Opção 2 — via Maven (desenvolvimento)

```powershell
$env:JAVA_HOME = "C:\Users\paulom\Projeto-Claude\.tools\jdk\jdk-21.0.13.1+2"
$env:PATH = "$env:JAVA_HOME\bin;C:\Users\paulom\Projeto-Claude\.tools\maven\apache-maven-3.9.9\bin;$env:PATH"
mvn spring-boot:run
```

Para recompilar após alterar código:

```powershell
mvn package -DskipTests
```

> Observação: com o app rodando a partir do jar, o Maven não consegue sobrescrever
> o arquivo — pare o app antes de recompilar.

## Estrutura do projeto

```
src/main/java/com/routine/
├── RoutineAppApplication.java        # main do Spring Boot
├── entity/Task.java                  # entidade (título, descrição, prazo, datas, concluída)
├── repository/TaskRepository.java    # Spring Data JPA
├── service/TaskService.java          # regras de negócio
└── controller/TaskController.java    # páginas + API REST

src/main/resources/
├── application.properties            # porta 8080, H2 em memória
└── templates/index.html              # página única (Bootstrap + CSS Apple + JS)
```

## Banco de dados

- **H2 em memória** (`jdbc:h2:mem:routinedb`) — as tarefas são apagadas ao reiniciar o app.
  Ideal para esta etapa; na próxima podemos trocar por PostgreSQL/MySQL com uma linha no `application.properties`.
- Console do H2 (para inspeção): http://localhost:8080/h2-console
  (JDBC URL: `jdbc:h2:mem:routinedb`, usuário `sa`, senha vazia)

## API

| Método | Rota               | Descrição                                  |
|--------|--------------------|--------------------------------------------|
| GET    | `/`                | Página principal (formulário + lista)      |
| GET    | `/tasks`           | Lista as tarefas (mais recente primeiro)   |
| POST   | `/tasks`           | Cria tarefa — JSON `{ "title": "...", "description": "...", "startAt": "2026-12-10T09:00:00", "endAt": "2026-12-12T18:30:00" }` |
| GET    | `/tasks/{id}`      | Busca uma tarefa                           |
| PUT    | `/tasks/{id}`      | Atualiza uma tarefa                        |
| PATCH  | `/tasks/{id}/toggle` | Alterna concluída/pendente               |
| DELETE | `/tasks/{id}`      | Exclui uma tarefa                          |

Validação: título é obrigatório (máx. 200 caracteres); descrição é opcional (máx. 1000);
`startAt`/`endAt` (prazo) são opcionais, no formato `yyyy-MM-ddTHH:mm:ss`, e o término
não pode ser anterior ao início. Título vazio retorna `400` com a mensagem de erro.

## Notificações do Windows

- No topo da página há o painel **Notificações do Windows** com o botão
  **Ativar notificações** (o navegador exige um clique para pedir permissão) e,
  depois de ativadas, o botão **Testar aviso**.
- A permissão usa a **Notification API** do navegador: no Windows (Chrome/Edge),
  o aviso aparece como banner e fica registrado no **Centro de Notificações**.
- Pré-requisitos: abrir em **http://localhost:8080** (contexto seguro) num
  navegador com suporte e permitir as notificações para o site. Se o Windows
  estiver em “Não perturbe”, o banner pode ser silenciado, mas o aviso fica no
  Centro de Notificações.
- As notificações do prazo são disparadas exatamente no **horário de início**
  (“prazo iniciado”) e no **horário de término** (“prazo termina agora”) de cada
  tarefa pendente. Se início e término forem iguais, só o aviso de término é enviado.
- Limite atual: a verificação roda enquanto a página do Routine estiver aberta
  (a cada 15s e ao voltar à aba). Se a página estiver fechada no horário, não há
  disparo — enviar com a página fechada exigiria um serviço/push no servidor.

## Testado

- `POST /tasks` válido → cria e aparece na lista; título vazio → `400`
- Criação pela interface (desktop e mobile) com toast de sucesso
- Concluir e reabrir tarefa pelo botão circular, com atualização imediata na tela
  (título riscado, selo “Concluída/Pendente” e contador no cabeçalho da lista)
- Editar título e descrição pelo modal (Salvar/Cancelar/ESC), incluindo adicionar
  e remover descrição, validar título vazio inline e preservar o estado
  concluída/pendente ao salvar
- Criar/editar tarefas com prazo com hora (`startAt`/`endAt`) pela API e pela interface,
  incluindo término anterior ao início (`400`), selo com horário na lista
  (“No prazo · Hoje às 08:00 → 15:30”, “Atrasada · …”) e remoção limpando os dois campos
- Painel de notificações do Windows com estados de permissão (ativar/testar/bloqueado/indisponível)
  e avisos no horário exato de início e de término do prazo (sem duplicidade)
- Layout responsivo conferido em desktop e em viewport mobile 375px (claro e escuro), incluindo o modal de edição
