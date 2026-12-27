# DepositLens — Vistoria de Entrada vs Saída e Extrato de Caução

**DepositLens** (`com.northfield.depositlens`) é um aplicativo Android offline-first de inspeção de propriedades e contabilidade de caução desenvolvido com Kotlin, Jetpack Compose, Material 3, Room, DataStore e Jetpack Glance.

## Principais Recursos
- **Cronograma de Diferenças Lado a Lado e Inspetor de Cômodos**: Organize cômodos por unidade e compare o estado de entrada com a vistoria de saída (`Inalterado`, `Desgaste Natural`, `Dano pelo Inquilino`, `Ausente`).
- **Tela de Cortina Dividida e Sobreposição Fantasma**: Arraste horizontalmente pelas fotos do cômodo e ajuste a opacidade da sobreposição para alinhamento preciso.
- **Motor de Depreciação por Uso Normal**: Rateio automático de vida útil para pintura interna (3 anos), carpete e forro (5 anos), luminárias (7 anos), eletrodomésticos (10 anos) e taxas de limpeza sem rateio.
- **Carimbo de Evidência Imutável**: Calcula resumos SHA-256 das fotos e incorpora marcas d'água de data e hora visíveis ouf EXIF.
- **Painel de Assinaturas Duplas e Exportações**: Exportações gratuitas offline em CSV e texto, além de relatórios PDF judiciais Pro, redação de delta neutro com IA do Firebase (`gemini-2.5-flash`) e sincronização opcional com Firestore.
- **Integração Nativa com Android**: Receptor de imagens compartilhadas, atalhos dinâmicos de aplicativos e widget de tela inicial Jetpack Glance.

## Desenvolvedor e Suporte
- **Empresa**: Northfield Software LTD (89 Queens Head Road, Birmingham, Reino Unido)
- **Suporte**: `maanindersinghsidhu@gmail.com`
- **Política de Privacidade**: [PRIVACY_POLICY.pt-BR.md](PRIVACY_POLICY.pt-BR.md)
