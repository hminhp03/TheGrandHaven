# Account export PDF dependencies

The application creates PDF attachments in memory with Apache PDFBox. Gson parses only the account privacy DAO's allowlisted data. The browser receives application/pdf, never a JSON download. Existing password, CSRF and ownership checks remain in AccountPrivacyServlet and AccountPrivacyServiceImpl.

Bundled dependencies (included in the WAR):

- Apache PDFBox app 2.0.37: https://pdfbox.apache.org/ ; jar from https://repo.maven.apache.org/maven2/org/apache/pdfbox/pdfbox-app/2.0.37/pdfbox-app-2.0.37.jar . Apache License 2.0 and notices are inside the jar.
- Gson 2.15.0: https://github.com/google/gson ; jar from https://repo.maven.apache.org/maven2/com/google/code/gson/gson/2.15.0/gson-2.15.0.jar . Apache License 2.0 is included in the jar.
- Noto Sans Regular/Bold: https://github.com/notofonts/noto-fonts/tree/main/hinted/ttf/NotoSans . Fonts and the upstream SIL Open Font License are bundled in src/java/fonts and copied as classpath resources. The PDF embeds subsets, so the deployment does not depend on fonts installed on Windows.

Validation: AccountDataPdfTest checks Vietnamese text, dates, money, multi-page history, page numbers and exclusion of unexpected credential fields. AccountPrivacyServletTest checks PDF attachment bytes and authorization. The preview under output/pdf uses synthetic data only. Personal exports are not written to server disk or logs.

SHA-256 checksums for the bundled jars:
- pdfbox-app-2.0.37.jar: 8339507B1F2C03228F50F16BABB6CEAD758A08153DB0DD02A3D651B58C6D80E0
- gson-2.15.0.jar: 96D3DD843DC2911DE01CDABCD50064CB9E860353102A0A78C96FD833D396FC7D