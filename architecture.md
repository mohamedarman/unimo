# Unified Cloud File Manager --- Android Technical Architecture

**Document type:** Technical Architecture\
**Version:** 1.0\
**Platform:** Native Android\
**Architecture baseline:** MVP\
**Primary cloud provider:** Google Drive API v3\
**Status:** Proposed baseline --- OAuth and Google restricted-scope
validation are release gates

------------------------------------------------------------------------

## 1. Purpose

This document defines the proposed native Android architecture for a
cloud file manager. The supplied web architecture is used as a reference
for capabilities and relationships, but its web-specific implementation
is replaced with Android-native components.

The application is not a website wrapped inside an Android shell. It is
a native Android application built with Kotlin and Jetpack Compose.

### 1.1 Architectural goals

-   Browse and manage files stored in Google Drive.
-   Support multiple connected Google accounts with strict account
    isolation.
-   Upload files from the device to Google Drive.
-   Download files from Google Drive to user-selected destinations.
-   Search, sort, and browse files and folders.
-   Support background transfers where Android permits them.
-   Integrate with Android's Storage Access Framework and sharing
    mechanisms.
-   Keep file content off our own servers.
-   Keep the MVP infrastructure small and auditable.

### 1.2 Core architectural decision

Google Drive is the primary source of truth for cloud files. The Android
application communicates with Google Drive directly for file metadata
and file-content operations.

The local Room database is a bounded metadata cache and operation store.
It is not a second cloud storage system.

------------------------------------------------------------------------

## 2. Architecture overview

``` mermaid
flowchart TB
    USER[User]

    subgraph ANDROID[Native Android Application]
        subgraph PRESENTATION[Presentation - Jetpack Compose]
            UI[App UI]
            HOME[Dashboard]
            BROWSER[Cloud File Browser]
            SEARCH[Search and Filters]
            TRANSFER_UI[Transfer Manager]
            SETTINGS[Settings and Accounts]
        end

        subgraph DOMAIN[Domain - Pure Kotlin]
            USECASES[Use Cases]
            FILES[File Management]
            ACCOUNTS[Account Management]
            SEARCH_ENGINE[Search Engine]
            TRANSFER_ENGINE[Transfer Engine]
            MODELS[Domain Models and Capabilities]
        end

        subgraph DATA[Data Layer]
            REPOSITORIES[Repositories]
            ROOM[Room Database]
            CACHE[Metadata and Thumbnail Cache]
            PAGING[Paging and Multi-account Merge]
        end

        subgraph SECURITY[Security]
            AUTH[OAuth Authorization Client]
            TOKEN_STORE[Encrypted Token Store]
            KEYSTORE[Android Keystore]
        end

        subgraph CLOUD[Cloud Provider Layer]
            PROVIDER_INTERFACE[CloudProvider Interface]
            DRIVE_PROVIDER[GoogleDriveProvider]
            DRIVE_CLIENT[Google Drive REST API Client]
            QUOTA[Quota Governor and Retry Policy]
        end

        subgraph PLATFORM[Android Platform Integration]
            WORK[WorkManager]
            SAF[Storage Access Framework]
            DOCUMENTS[DocumentsProvider]
            SHARING[FileProvider and Android Sharesheet]
            PHOTO_PICKER[Android Photo Picker]
        end
    end

    subgraph GOOGLE[Google Services]
        OAUTH[Google OAuth 2.0]
        DRIVE_API[Google Drive API v3]
        ACCOUNT_A[Google Account A]
        ACCOUNT_B[Google Account B]
        ACCOUNT_N[Google Account N]
    end

    subgraph OPTIONAL[Optional Backend - Only If Validated Necessary]
        TOKEN_EXCHANGE[Stateless OAuth Token Exchange]
    end

    USER --> UI
    UI --> HOME
    UI --> BROWSER
    UI --> SEARCH
    UI --> TRANSFER_UI
    UI --> SETTINGS

    HOME --> USECASES
    BROWSER --> USECASES
    SEARCH --> USECASES
    TRANSFER_UI --> USECASES
    SETTINGS --> USECASES

    USECASES --> FILES
    USECASES --> ACCOUNTS
    USECASES --> SEARCH_ENGINE
    USECASES --> TRANSFER_ENGINE
    USECASES --> MODELS

    FILES --> REPOSITORIES
    ACCOUNTS --> REPOSITORIES
    SEARCH_ENGINE --> REPOSITORIES
    TRANSFER_ENGINE --> REPOSITORIES

    REPOSITORIES --> ROOM
    REPOSITORIES --> CACHE
    REPOSITORIES --> PAGING

    ACCOUNTS --> AUTH
    AUTH --> TOKEN_STORE
    TOKEN_STORE --> KEYSTORE
    AUTH --> OAUTH

    REPOSITORIES --> PROVIDER_INTERFACE
    TRANSFER_ENGINE --> PROVIDER_INTERFACE
    PROVIDER_INTERFACE --> DRIVE_PROVIDER
    DRIVE_PROVIDER --> DRIVE_CLIENT
    DRIVE_PROVIDER --> QUOTA
    DRIVE_CLIENT --> DRIVE_API

    OAUTH --> ACCOUNT_A
    OAUTH --> ACCOUNT_B
    OAUTH --> ACCOUNT_N
    DRIVE_API --> ACCOUNT_A
    DRIVE_API --> ACCOUNT_B
    DRIVE_API --> ACCOUNT_N

    TRANSFER_ENGINE --> WORK
    SAF --> TRANSFER_ENGINE
    PHOTO_PICKER --> TRANSFER_ENGINE
    DOCUMENTS --> REPOSITORIES
    SHARING --> TRANSFER_ENGINE

    AUTH -. conditional .-> TOKEN_EXCHANGE
    TOKEN_EXCHANGE -.-> OAUTH
```

### 2.1 Main layers

  -----------------------------------------------------------------------
  Layer                               Main responsibility
  ----------------------------------- -----------------------------------
  Presentation                        Native screens, navigation, UI
                                      state, and user interaction

  Domain                              Provider-independent business rules
                                      and use cases

  Data                                Repository implementations, Room
                                      persistence, cache, and paging

  Cloud                               Google Drive provider
                                      implementation and API
                                      communication

  Security                            OAuth lifecycle, secure token
                                      storage, and redacted logging

  Android integration                 WorkManager, SAF,
                                      DocumentsProvider, and sharing
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## 3. Mapping from the web reference architecture

The original web diagram is a capability reference. Its web-specific
components are replaced as follows.

  -----------------------------------------------------------------------
  Web reference component             Android replacement
  ----------------------------------- -----------------------------------
  React or web client                 Kotlin + Jetpack Compose

  Drive interface and upload panel    Native dashboard, browser, and
                                      upload screens

  HTTP application/server routes      Android domain use cases and
                                      repositories

  MySQL data store                    Local Room database for bounded
                                      metadata and operation state

  S3-compatible storage               Not included in MVP; Google Drive
                                      remains primary cloud storage

  Google Drive integration            GoogleDriveProvider

  Web authentication routes           Android OAuth authorization flow

  Session guard middleware            Account and token lifecycle
                                      management

  Web upload routing                  Transfer engine + WorkManager +
                                      GoogleDriveProvider

  Quota policy routes                 Client-side quota governor and
                                      bounded retry policy

  File streaming routes               Direct device-to-Google Drive
                                      streaming

  Public links and invitations        Android sharing plus Google Drive
                                      permission/link features, if
                                      included in product scope

  Web routing                         Android Navigation

  Web file pages                      Native file browser and folder
                                      screens
  -----------------------------------------------------------------------

**Important:** The original diagram shows both S3-compatible storage and
Google Drive. This MVP architecture does not retain dual cloud storage.
Files are not silently copied to an additional storage provider.

------------------------------------------------------------------------

## 4. Android project and module structure

The recommended MVP uses a small Gradle build with clear dependency
boundaries.

``` text
CloudFileManager/
│
├── app/
│   ├── src/main/
│   │   ├── java/.../ui/
│   │   │   ├── dashboard/
│   │   │   ├── browser/
│   │   │   ├── search/
│   │   │   ├── transfer/
│   │   │   └── settings/
│   │   ├── navigation/
│   │   ├── workers/
│   │   └── platform/
│   │       ├── documents/
│   │       └── sharing/
│   └── build.gradle.kts
│
├── domain/
│   ├── models/
│   ├── usecases/
│   ├── repositories/
│   └── provider/
│
├── data/
│   ├── repository/
│   ├── database/
│   ├── cache/
│   └── paging/
│
├── cloud/
│   └── google/
│       ├── GoogleDriveProvider.kt
│       ├── GoogleAuthClient.kt
│       ├── TokenStore.kt
│       ├── drive/
│       │   ├── DriveApi.kt
│       │   ├── DriveQueries.kt
│       │   ├── DriveMappers.kt
│       │   ├── DriveErrors.kt
│       │   └── DriveScopes.kt
│       └── quota/
│           ├── QuotaGovernor.kt
│           └── RetryPolicy.kt
│
├── core/
│   ├── result/
│   ├── dispatchers/
│   ├── logging/
│   └── testing/
│
├── build.gradle.kts
├── settings.gradle.kts
└── gradle/libs.versions.toml
```

### 4.1 Module responsibilities

#### `:app`

-   Android application entry point.
-   Jetpack Compose UI and navigation.
-   Dependency container and application wiring.
-   WorkManager workers.
-   Android DocumentsProvider and FileProvider integration.
-   Application lifecycle and platform-specific behavior.

#### `:domain`

-   Pure Kotlin business models.
-   Use cases and repository contracts.
-   Provider-independent file and account logic.
-   Capability models.
-   No Android framework, Room, HTTP, or Google Drive types.

#### `:data`

-   Repository implementations.
-   Room entities and DAOs.
-   Cache policy and invalidation.
-   Paging and multi-account result merging.
-   Mapping between provider data and domain models.

#### `:cloud`

-   Google Drive provider implementation.
-   OAuth/authorization integration.
-   Google Drive REST API client.
-   Request construction and response mapping.
-   Provider error classification.
-   Quota governance and retry policy.

#### `:core`

-   Shared result/error types.
-   Dispatchers and logging abstractions.
-   Test fakes and fixtures.
-   Small cross-cutting utilities.

Features should initially be packages inside `:app`, not separate Gradle
modules for every screen. Extract a feature module only when a real
reuse, ownership, or build boundary appears.

------------------------------------------------------------------------

## 5. Dependency rules

``` mermaid
flowchart TB
    APP[Presentation / Android App]
    DOMAIN[Domain - Pure Kotlin]
    DATA[Data Implementations]
    CLOUD[Google Drive Provider]
    CORE[Core Utilities]

    APP --> DOMAIN
    APP --> DATA
    DATA --> DOMAIN
    DATA --> CLOUD
    CLOUD --> DOMAIN
    APP --> CORE
    DATA --> CORE
    CLOUD --> CORE
```

Rules:

1.  Domain contains no Android framework imports.
2.  Domain does not know about Room, OkHttp, or Google Drive.
3.  Data does not import presentation/UI types.
4.  Only the data and cloud implementation layers know provider and
    persistence details.
5.  Dependencies point toward stable abstractions.
6.  UI screens call use cases, not Google Drive API methods directly.

------------------------------------------------------------------------

## 6. Domain and provider architecture

The domain layer defines a provider-independent contract. The Google
implementation lives in the cloud layer.

### 6.1 Core operations

The provider contract should support the operations required by the
product:

``` kotlin
interface CloudProvider {
    suspend fun listFiles(
        accountId: LocalAccountId,
        parent: FileRef?,
        pageToken: String?
    ): FilePage

    suspend fun searchFiles(
        accountId: LocalAccountId,
        query: SearchQuery
    ): FilePage

    suspend fun upload(
        accountId: LocalAccountId,
        source: ContentSource,
        parent: FileRef?,
        progress: ProgressSink
    ): TransferResult

    suspend fun download(
        accountId: LocalAccountId,
        ref: FileRef,
        destination: TransferDestination,
        progress: ProgressSink
    ): TransferResult

    suspend fun rename(
        accountId: LocalAccountId,
        ref: FileRef,
        newName: String
    ): CloudFile

    suspend fun move(
        accountId: LocalAccountId,
        ref: FileRef,
        newParent: FileRef
    ): CloudFile

    suspend fun trash(
        accountId: LocalAccountId,
        ref: FileRef
    )

    suspend fun createFolder(
        accountId: LocalAccountId,
        parent: FileRef?,
        name: String
    ): CloudFile

    suspend fun accountInfo(
        accountId: LocalAccountId
    ): CloudAccountInfo

    suspend fun usage(
        accountId: LocalAccountId
    ): StorageUsage

    suspend fun revokeAccess(
        accountId: LocalAccountId
    )
}
```

The exact Kotlin types should be defined in the domain module. The
interface is an architectural contract, not a claim that every operation
has already been implemented.

### 6.2 Important domain use cases

-   `ConnectAccount`
-   `DisconnectAccount`
-   `ListFiles`
-   `ListFolders`
-   `SearchFiles`
-   `UploadFile`
-   `DownloadFile`
-   `RenameFile`
-   `MoveFile`
-   `TrashFile`
-   `CreateFolder`
-   `GetStorageUsage`
-   `GetTransferStatus`
-   `ClearCache`

### 6.3 Capability-based UI

The UI must not assume that every operation is supported for every
account or file. Provider capabilities and the result of the actual
provider operation determine which actions are available.

------------------------------------------------------------------------

## 7. Multi-account architecture

Every provider operation is explicitly scoped to a connected account.

``` mermaid
flowchart TB
    USER[User]
    MANAGER[Account Manager]

    USER --> MANAGER

    MANAGER --> A[Account A Context]
    MANAGER --> B[Account B Context]
    MANAGER --> C[Account N Context]

    A --> REPO_A[Account A Repository Context]
    B --> REPO_B[Account B Repository Context]
    C --> REPO_C[Account N Repository Context]

    REPO_A --> DRIVE_A[Google Drive - A]
    REPO_B --> DRIVE_B[Google Drive - B]
    REPO_C --> DRIVE_C[Google Drive - N]
```

### 7.1 Isolation invariants

-   Every file has an `accountId`.
-   Every cache key includes an `accountId`.
-   Every provider operation receives an explicit account context.
-   A file reference from one account cannot be used with another
    account.
-   Disconnecting an account removes its local roots and account-scoped
    cached data.
-   A caller-supplied account identifier from another app is never
    trusted without validation.
-   Cross-account moves are not part of the MVP unless explicitly
    designed and tested.

### 7.2 Account disconnection

When an account is disconnected:

1.  Stop or cancel its eligible pending operations.
2.  Revoke authorization where supported and requested.
3.  Delete its local token material.
4.  Delete account-scoped cache and database records.
5.  Remove its DocumentsProvider root.
6.  Notify Android that the available document roots changed.

The exact order must handle failures safely and must not leave an
account appearing connected after its credentials have been removed.

------------------------------------------------------------------------

## 8. Authentication and token security

### 8.1 Authentication flow

``` mermaid
sequenceDiagram
    actor User
    participant App as Android App
    participant Auth as OAuth Authorization
    participant Google as Google OAuth
    participant Store as Secure Token Store
    participant Drive as Google Drive API

    User->>App: Connect Google account
    App->>Auth: Start authorization
    Auth->>Google: Request user consent
    Google-->>Auth: Authorization result
    Auth-->>App: Return authorization result
    App->>Store: Store credentials securely
    App->>Drive: Request account information
    Drive-->>App: Account information
    App-->>User: Account connected
```

The authorization implementation must use a currently supported Android
authorization path. The exact flow and refresh-token behavior must be
validated before the application depends on it.

### 8.2 Token storage

-   Use Android Keystore-backed encryption for token material.
-   Do not store access or refresh tokens in Room.
-   Exclude sensitive token storage from Android backup.
-   Never log authorization codes, tokens, or verifiers.
-   Clear account credentials on disconnect.
-   Handle token expiry and revocation explicitly.

### 8.3 OAuth validation gates

The supplied architecture identifies these unresolved questions:

  -----------------------------------------------------------------------
  Question                Why it matters          Status
  ----------------------- ----------------------- -----------------------
  Is the chosen Android   Determines reliable     Must validate
  authorization flow      long-lived access       
  suitable for Drive                              
  authorization and                               
  refresh-token                                   
  lifecycle?                                      

  Is a client-only PKCE   Determines whether a    Must validate
  flow viable?            backend is needed       

  Is this multi-account   Could block the         Blocking validation
  file-manager            product's intended      
  application type        feature set             
  permitted for the                               
  required restricted                             
  scope?                                          

  What security           Affects release cost    Must validate
  assessment applies?     and compliance          
  -----------------------------------------------------------------------

Do not treat these as solved implementation details.

------------------------------------------------------------------------

## 9. Google Drive integration

### 9.1 Provider structure

``` text
cloud/google/
├── GoogleDriveProvider.kt
├── GoogleAuthClient.kt
├── TokenStore.kt
├── drive/
│   ├── DriveApi.kt
│   ├── DriveQueries.kt
│   ├── DriveMappers.kt
│   ├── DriveErrors.kt
│   └── DriveScopes.kt
└── quota/
    ├── QuotaGovernor.kt
    └── RetryPolicy.kt
```

### 9.2 API responsibilities

  -----------------------------------------------------------------------
  Component                           Responsibility
  ----------------------------------- -----------------------------------
  `GoogleDriveProvider`               Implements the domain provider
                                      contract

  `DriveApi`                          Sends Google Drive REST API
                                      requests

  `DriveQueries`                      Builds and validates Drive query
                                      parameters

  `DriveMappers`                      Converts provider responses to
                                      domain models

  `DriveErrors`                       Maps HTTP/provider errors to
                                      application errors

  `DriveScopes`                       Centralizes requested OAuth scopes

  `QuotaGovernor`                     Limits concurrent requests and
                                      manages request pressure

  `RetryPolicy`                       Bounded retries with backoff and
                                      jitter
  -----------------------------------------------------------------------

### 9.3 API behavior

-   Request only the fields needed by each screen.
-   Use pagination for large folder listings.
-   Treat provider file IDs as opaque identifiers.
-   Do not assume a cached file list is current.
-   Use provider-confirmed results before updating local mutation state.
-   Handle rate limits and transient server errors with bounded retry
    behavior.
-   Do not treat every HTTP 403 response as a simple permission denial;
    inspect the provider error reason.

### 9.4 OAuth scope decision

The product's ability to browse an entire Drive account may require a
restricted scope. A smaller per-file scope such as `drive.file` is not
automatically an equivalent replacement for full account browsing.

The final scope must be the minimum scope that genuinely supports the
approved product functionality. Google verification requirements and
application eligibility must be checked before release.

------------------------------------------------------------------------

## 10. File upload architecture

``` mermaid
sequenceDiagram
    actor User
    participant UI as Compose UI
    participant SAF as Android SAF
    participant Domain as Upload Use Case
    participant Worker as WorkManager
    participant Provider as GoogleDriveProvider
    participant Drive as Google Drive API
    participant DB as Room

    User->>UI: Tap Upload
    UI->>SAF: Open document picker
    SAF-->>UI: Selected content URI
    UI->>Domain: Upload request
    Domain->>DB: Record pending operation
    Domain->>Worker: Enqueue eligible transfer
    Worker->>Provider: Upload content
    Provider->>Drive: Upload request
    Drive-->>Provider: Confirmed file result
    Provider-->>Worker: Transfer result
    Worker->>DB: Update operation and cache
    Worker-->>UI: Progress/completion state
```

### 10.1 Upload rules

-   Use `ACTION_OPEN_DOCUMENT` or the appropriate Android picker.
-   Do not request broad storage permissions when a system picker is
    sufficient.
-   Preserve URI permissions as required for deferred work.
-   Use resumable upload when validated and supported by the selected
    implementation.
-   Support cancellation and progress reporting.
-   Do not mark an upload complete until the provider confirms it.
-   If a network failure leaves the result uncertain, reconcile with
    Drive before retrying to avoid accidental duplicate uploads.

------------------------------------------------------------------------

## 11. File download architecture

``` mermaid
sequenceDiagram
    actor User
    participant UI as Compose UI
    participant Domain as Download Use Case
    participant Worker as WorkManager
    participant Provider as GoogleDriveProvider
    participant Drive as Google Drive API
    participant Dest as Device Destination

    User->>UI: Select Download
    UI->>Domain: Download request
    Domain->>Worker: Enqueue eligible transfer
    Worker->>Provider: Download file
    Provider->>Drive: Retrieve file content
    Drive-->>Provider: Content stream
    Provider->>Dest: Write stream
    Dest-->>Provider: Write completed
    Provider-->>Worker: Transfer result
    Worker-->>UI: Completion state
```

### 11.1 Download destinations

-   App-managed temporary cache for previews.
-   A user-selected destination through `ACTION_CREATE_DOCUMENT`.
-   A user-selected document tree where appropriate.
-   A temporary FileProvider URI for opening or sharing a downloaded
    file.

Partial downloads must never be presented as completed files.

------------------------------------------------------------------------

## 12. Android system integration

  -----------------------------------------------------------------------
  Android component                   Purpose
  ----------------------------------- -----------------------------------
  `ACTION_OPEN_DOCUMENT`              Select a file for upload

  `ACTION_OPEN_DOCUMENT_TREE`         Select a destination folder

  `ACTION_CREATE_DOCUMENT`            Export a downloaded file

  Photo Picker                        Select photos and videos

  `FileProvider`                      Share temporary app-managed files

  `DocumentsProvider`                 Expose connected cloud accounts to
                                      compatible Android file pickers

  WorkManager                         Execute eligible background
                                      transfer work
  -----------------------------------------------------------------------

### 12.1 DocumentsProvider behavior

-   One root per connected account.
-   Return zero roots when no accounts are connected.
-   Validate every document ID and its account context before accessing
    Drive.
-   Remove disconnected account roots immediately.
-   Avoid network calls in `isChildDocument`.
-   Use a pipe or cache-then-serve strategy for document streaming,
    subject to testing.

A DocumentsProvider must be enabled and used through Android's supported
document-picker integration. It does not make the app the system file
manager.

------------------------------------------------------------------------

## 13. Local database architecture

Room stores metadata and operation state needed by the application.
Google Drive remains authoritative for cloud files.

### 13.1 Initial entities

  -----------------------------------------------------------------------
  Entity                              Purpose
  ----------------------------------- -----------------------------------
  `Account`                           Connected account metadata and
                                      connection state

  `CachedFile`                        Account-scoped file metadata

  `CachedFolder`                      Account-scoped folder metadata, if
                                      separately needed

  `PendingOperation`                  Upload/download operation state

  `ThumbnailCache`                    Thumbnail cache metadata and
                                      eviction information
  -----------------------------------------------------------------------

### 13.2 Illustrative SQL schema

``` sql
CREATE TABLE Account (
    accountId TEXT PRIMARY KEY,
    email TEXT,
    displayName TEXT,
    connectionStatus TEXT
);

CREATE TABLE CachedFile (
    accountId TEXT NOT NULL,
    fileId TEXT NOT NULL,
    fileName TEXT NOT NULL,
    mimeType TEXT,
    parentId TEXT,
    modifiedTime TEXT,
    size INTEGER,
    PRIMARY KEY (accountId, fileId)
);

CREATE TABLE PendingOperation (
    operationId TEXT PRIMARY KEY,
    accountId TEXT NOT NULL,
    fileId TEXT,
    operationType TEXT NOT NULL,
    status TEXT NOT NULL,
    progress INTEGER DEFAULT 0
);
```

This is a starting illustration, not a complete production migration.
Production entities must include required indexes, constraints,
timestamps, error state, and migration handling.

### 13.3 Cache rules

1.  Cache only what is necessary.
2.  Bound thumbnail and temporary-file cache sizes.
3.  Include `accountId` in every account-scoped cache key.
4.  Update cache after provider confirmation.
5.  Clear account-specific cache on disconnect.
6.  Label stale cached information appropriately.
7.  Provide a way for users to clear cache.
8.  Do not represent cached results as live provider state.

------------------------------------------------------------------------

## 14. Search, paging, and multi-account results

-   Search each connected account using its own authorization context.
-   Keep search results bounded in memory.
-   Use provider pagination for large result sets.
-   Merge account results on-device.
-   Do not claim globally exact pagination or ordering across
    independently paged accounts.
-   Disclose approximate global ordering where applicable.
-   Avoid building a server-side index of user file metadata in the MVP.

------------------------------------------------------------------------

## 15. Security architecture

### 15.1 Security layers

  -----------------------------------------------------------------------
  Layer                               Controls
  ----------------------------------- -----------------------------------
  Build and supply chain              Dependency verification, lockfiles,
                                      static analysis, secret scanning

  Device at rest                      Keystore-backed token protection,
                                      no tokens in Room, backup
                                      exclusions

  Network                             HTTPS/TLS, platform-trusted
                                      certificates, no trust-all
                                      configuration

  Application logic                   Account-scoped calls, capability
                                      checks, provider confirmation

  Android integration                 Validate document IDs, URI
                                      permissions, and incoming intents

  Observability                       Redacted logs and aggregate metrics
                                      only
  -----------------------------------------------------------------------

### 15.2 Non-negotiable rules

-   Never put client secrets in the Android application.
-   Never log access tokens, refresh tokens, authorization codes, or
    file contents.
-   Never disable TLS certificate verification.
-   Never trust an account ID supplied by another application.
-   Never use a file reference without validating its account context.
-   Never update a file mutation as successful before provider
    confirmation.
-   Never allow one account's cached data to appear under another
    account.

------------------------------------------------------------------------

## 16. Error handling and reliability

The application should use typed errors rather than displaying raw
provider responses.

  -----------------------------------------------------------------------
  Condition                           Expected application behavior
  ----------------------------------- -----------------------------------
  No network                          Explain that cloud operations
                                      require connectivity

  Unauthorized / expired token        Attempt the supported refresh path
                                      or request reauthorization

  Permission failure                  Explain that the account lacks the
                                      required access

  Rate limited                        Apply bounded backoff and retry
                                      policy

  Provider server error               Retry only when safe and within
                                      limits

  File not found                      Refresh metadata and report that
                                      the file is unavailable

  Upload outcome uncertain            Reconcile with provider before
                                      retrying

  Account disconnected                Stop account operations and clear
                                      its local state safely

  Insufficient device space           Stop transfer and explain the
                                      destination-space issue
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## 17. Backend architecture decision

### 17.1 MVP decision: no full backend

The MVP does not require:

-   MySQL server.
-   S3-compatible storage.
-   Express application server.
-   Server-side file processing.
-   Server-side search index.
-   Kubernetes or microservices.
-   Message broker or service mesh.

### 17.2 Optional stateless OAuth service

A small stateless OAuth token-exchange service may be introduced only if
the validated Android authorization flow requires it.

``` mermaid
flowchart LR
    APP[Android Application]
    EDGE[TLS Edge and Rate Limit]
    SERVICE[Stateless OAuth Service]
    GOOGLE[Google OAuth Token Endpoint]
    LOG[Redacted Operational Metrics]

    APP -->|HTTPS authorization exchange| EDGE
    EDGE --> SERVICE
    SERVICE -->|HTTPS| GOOGLE
    SERVICE --> LOG
```

Required properties:

-   Stateless; no database.
-   No file-content handling.
-   No persistent token storage.
-   Exact redirect URI allowlist.
-   Strict request validation.
-   Aggressive rate limiting.
-   No logging of request bodies, codes, verifiers, or tokens.
-   Any client secret is held only in a managed server-side secret
    store, if the selected flow legitimately requires one.

This backend is conditional, not part of the default MVP.

------------------------------------------------------------------------

## 18. Deployment and release environments

  Environment   Distribution            Purpose
  ------------- ----------------------- ----------------------------------
  Debug         Local debug APK         Development and local testing
  Internal      Play Internal testing   Team and OAuth integration tests
  Closed beta   Play Closed testing     Real-user validation
  Production    Play Production         Public release

### 18.1 Release controls

-   Keep upload keystore and passwords outside the repository.
-   Use Play App Signing for production distribution.
-   Keep debug and release application IDs distinct where useful.
-   Never disable TLS verification in debug or release.
-   Remove debug logs and test endpoints from release builds.
-   Scan release artifacts for secrets.
-   Pin and verify dependencies.
-   Test account isolation and disconnect behavior before release.

------------------------------------------------------------------------

## 19. Testing strategy

### Unit tests

-   Domain use cases.
-   Repository mapping.
-   Search query construction.
-   Account-scoped data access.
-   Retry and quota policy.
-   Transfer state transitions.

### Integration tests

-   Google authorization lifecycle.
-   Drive API response mapping.
-   Room persistence and migrations.
-   Upload and download flows.
-   Cache invalidation.
-   Account disconnect.

### Android instrumentation tests

-   File picker integration.
-   URI permission handling.
-   DocumentsProvider behavior.
-   FileProvider sharing.
-   Background transfer behavior.
-   Process death and transfer recovery.

### Mandatory security tests

-   Account A cannot read Account B's file reference.
-   A disconnected account cannot continue normal provider operations.
-   Tokens never appear in Room or logs.
-   Untrusted incoming account IDs are rejected.
-   Partial transfers are not presented as complete.
-   Uncertain uploads are reconciled before retry.

------------------------------------------------------------------------

## 20. Development roadmap

  -----------------------------------------------------------------------
  Phase                   Deliverable             Priority
  ----------------------- ----------------------- -----------------------
  0                       Validate Google scope   Blocking
                          eligibility, OAuth      
                          flow, and compliance    
                          requirements            

  1                       Android project, Gradle First
                          modules, Compose theme, 
                          navigation              

  2                       Google authorization    Critical
                          and secure account      
                          connection              

  3                       Google Drive API client Critical
                          and account information 

  4                       File and folder browser High

  5                       Upload and download     High
                          engine                  

  6                       Room metadata cache and High
                          operation tracking      

  7                       Multiple accounts and   High
                          isolation tests         

  8                       Search, sorting,        Medium
                          filters, and paging     

  9                       Sharing and             Medium
                          DocumentsProvider       
                          integration             

  10                      Security review, beta   Final
                          testing, and Play Store 
                          release                 
  -----------------------------------------------------------------------

Do not build all phases at once. First validate the authorization and
restricted-scope feasibility, then establish a working single-account
vertical slice.

------------------------------------------------------------------------

## 21. Decisions and unresolved questions

  -----------------------------------------------------------------------
  ID                      Question / decision     Status
  ----------------------- ----------------------- -----------------------
  ADR-01                  Native Android          Chosen
                          application rather than 
                          web wrapper             

  ADR-02                  Kotlin + Jetpack        Proposed
                          Compose                 

  ADR-03                  Google Drive as MVP     Chosen
                          cloud provider          

  ADR-04                  Room for bounded local  Chosen
                          metadata cache          

  ADR-05                  No full backend by      Chosen
                          default                 

  ADR-06                  File bytes move         Chosen
                          directly between device 
                          and Google Drive        

  Q-01                    Suitable Android        Requires validation
                          authorization and       
                          refresh-token lifecycle 

  Q-02                    Client-only PKCE        Requires validation
                          viability               

  Q-03                    Applicable OAuth        Requires validation
                          security assessment     
                          tier                    

  Q-04                    Eligibility of the      Blocking validation
                          intended app type for   
                          required restricted     
                          scopes                  

  Q-05                    Final minimum OAuth     Requires validation
                          scopes                  

  Q-06                    Drive API quotas and    Measure and validate
                          search/listing limits   

  Q-07                    Thumbnail URL lifetime  Requires validation
                          and cache behavior      

  Q-08                    Multi-account global    Product decision
                          search/paging           
                          expectations            

  Q-09                    Resumable upload        Requires validation
                          implementation and      
                          recovery                

  Q-10                    Final Android minimum   Product/build decision
                          SDK                     

  Q-11                    DocumentsProvider       Requires validation
                          streaming limits and    
                          behavior                
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## 22. Final architecture baseline

  -----------------------------------------------------------------------
  Area                                Selected technology / approach
  ----------------------------------- -----------------------------------
  Platform                            Native Android

  Language                            Kotlin

  UI                                  Jetpack Compose

  Architecture                        Clean Architecture with repository
                                      pattern

  Local database                      Room / SQLite

  Cloud storage                       Google Drive

  Cloud integration                   Google Drive REST API v3

  Authentication                      Supported Google OAuth
                                      authorization flow

  Secure credential storage           Android Keystore-backed encrypted
                                      storage

  Background transfers                WorkManager

  File selection                      Storage Access Framework and Photo
                                      Picker

  Cloud document integration          DocumentsProvider

  File sharing                        FileProvider and Android Sharesheet

  Backend                             None by default; optional stateless
                                      OAuth service

  File-content proxy                  Not permitted in this architecture
  -----------------------------------------------------------------------

**Architecture principle:** Build only the infrastructure required by
validated product needs. Keep account isolation, token lifecycle,
provider behavior, and transfer reliability explicit in the application
rather than hiding them behind unnecessary server infrastructure.

------------------------------------------------------------------------

## 23. Implementation readiness checklist

-   [ ] Confirm Google OAuth application eligibility.
-   [ ] Confirm required Drive scopes and verification path.
-   [ ] Validate Android authorization and refresh-token behavior.
-   [ ] Decide whether a stateless OAuth backend is actually required.
-   [ ] Install and pin JDK and Android SDK versions.
-   [ ] Create the Gradle project and modules.
-   [ ] Implement domain models and provider contract.
-   [ ] Implement secure account connection.
-   [ ] Connect one Google account and retrieve account information.
-   [ ] Implement account-scoped file listing.
-   [ ] Add Room cache and migration tests.
-   [ ] Implement upload and download.
-   [ ] Add multi-account isolation tests.
-   [ ] Validate Android system picker and sharing integration.
-   [ ] Complete security and release checks.

**End of document.**
