# プライバシーポリシー — DepositLens

**発効日:** 2026年12月27日  
**開発者:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**住所:** 89 Queens Head Road, Birmingham, UK  
**オンラインURL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deposit-lens

## 1. オフラインファーストのローカルストレージ
DepositLensは、強制的なアカウント登録やサインアップ壁なしで、デフォルトで100%オフラインで動作します。点検ユニット、ルームチェックリスト、減価償却計算、署名ストローク、スタンプされた点検写真は、デバイス上のプライベートアプリストレージ（Roomデータベース、DataStoreプリファレンス、ローカルファイル）内にローカルに保存されます。

## 2. カメラと共有写真へのアクセス
DepositLensは、点検中に部屋の写真撮影を選択した場合にのみ `android.permission.CAMERA` を要求し、Androidシェアシートを介して明示的に選択または共有した画像にアクセスしてSHA-256証拠ハッシュを計算し、可視の日時ウォーターマークを適用します。

## 3. オプションのProクラウド同期とFirebase AI Logic
- **オプションのGoogleサインイン & クラウドFirestore同期**: 設定でGoogle Credential Managerを介してサインインすることを選択した場合、レコードは認証されたユーザーパスと `deposit-lens` という名前のFirestoreデータベースに分離されます。
- **Firebase AI Logic (`gemini-2.5-flash`)**: オンライン時にProプランで **中立的デルタ案を作成 (AI)** を明示的にタップすると、選択された部屋のペアのメタデータと写真が、中立的な状態サマリーを生成する目的でのみFirebase AI Logicに送信されます。データがサードパーティの広告に使用されることはありません。

## 4. Google Play Billing
サブスクリプションおよび買い切りのProアンロックは、Google Play Billingによって直接処理されます。Northfield Software LTDは、お支払いカードの詳細を受け取ったり保存したりすることはありません。

## 5. データ削除と連絡先
いつでもデバイス上でユニットをローカルに削除したり、設定でサインアウトしたり、`maanindersinghsidhu@gmail.com` に連絡してクラウドレコードの削除をリクエストしたりできます。
