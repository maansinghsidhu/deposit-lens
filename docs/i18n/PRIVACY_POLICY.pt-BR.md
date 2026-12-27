# Política de Privacidade — DepositLens

**Data de Vigência:** 27 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Endereço:** 89 Queens Head Road, Birmingham, Reino Unido  
**URL Online:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deposit-lens

## 1. Armazenamento Local Offline
O DepositLens opera 100% offline por padrão, sem exigência de conta obrigatória. Unidades de inspeção, listas de cômodos, cálculos de depreciação, assinaturas e fotos carimbadas são armazenados localmente no seu dispositivo no armazenamento privado do aplicativo (banco de dados Room, preferências DataStore e arquivos locais).

## 2. Acesso à Câmera e Fotos Compartilhadas
O DepositLens solicita `android.permission.CAMERA` apenas quando você decide fotografar um cômodo durante uma vistoria, e acessa imagens compartilhadas explicitamente para calcular hashes SHA-256 e aplicar marcas d'água de data e hora.

## 3. Sincronização em Nuvem Pro Opcional e Lógica de IA do Firebase
- **Login Opcional com Google e Sincronização no Cloud Firestore**: Se você optar por entrar via Google Credential Manager nas Configurações, seus registros são isolados no seu caminho de usuário autenticado no banco de dados `deposit-lens`.
- **Lógica de IA do Firebase (`gemini-2.5-flash`)**: Quando você toca explicitamente em **Gerar Delta Neutro (IA)** em um plano Pro enquanto está online, os metadatos e fotos selecionados são enviados à lógica de IA do Firebase exclusivamente para gerar um resumo neutro de condição. Nenhum dado é usado para publicidade de terceiros.

## 4. Google Play Billing
Assinaturas e desbloqueios Pro únicos são processados diretamente pelo Google Play Billing. A Northfield Software LTD nunca recebe ou armazena os dados do seu cartão de pagamento.

## 5. Exclusão de Dados e Contato
Você pode excluir qualquer unidade localmente a qualquer momento, sair da conta nas Configurações ou solicitar a exclusão de registros na nuvem entrando em contato com `maanindersinghsidhu@gmail.com`.
