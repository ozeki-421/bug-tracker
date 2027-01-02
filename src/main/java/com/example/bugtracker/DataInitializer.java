package com.example.bugtracker;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// 起動時に、データが0件なら架空のサンプルを登録する
@Component
public class DataInitializer implements CommandLineRunner {

    private final BugRepository bugRepository;

    public DataInitializer(BugRepository bugRepository) {
        this.bugRepository = bugRepository;
    }

    @Override
    public void run(String... args) {
        // すでにデータがあれば何もしない
        if (bugRepository.count() > 0) {
            return;
        }

        bugRepository.saveAll(List.of(
                sample("外来予約の登録ボタンを連打すると予約が二重に作られる",
                        BugType.DEFECT, BugStatus.NEW, Severity.HIGH,
                        "予約管理システムB", "サンプル病院",
                        "予約登録画面で「登録」を続けて2回押すと、同じ日時の予約が2件作成される。1件だけ登録されることが期待値。",
                        "予約枠に空きがある診療科の外来予約データ（架空）",
                        "Windows 11 / Chrome", "山田", "佐藤"),
                sample("検査結果一覧の並び順の仕様を確認したい",
                        BugType.SPEC_CHECK, BugStatus.NEW, Severity.LOW,
                        "電子カルテA", "テスト医院",
                        "検査結果一覧が検査日の古い順で表示される。新しい順が正しいのか、仕様を確認したい。",
                        "検査日が異なる検査結果が3件以上ある患者データ（架空）",
                        "Windows 11 / Edge", "鈴木", "高橋"),
                sample("処方箋の印刷で薬品名の末尾が欠ける",
                        BugType.DEFECT, BugStatus.FIXING, Severity.HIGH,
                        "電子カルテA", "サンプル病院",
                        "薬品名が長い場合、処方箋の印刷結果で末尾の文字が切れて読めない。折り返して全文を印字する必要がある。",
                        "薬品名が30文字以上の処方を含む入院中の患者データ（架空）",
                        "Windows 11 / Chrome / A4プリンタ", "佐藤", "山田"),
                sample("病棟マップで退院済みの病床が使用中のまま表示される",
                        BugType.DEFECT, BugStatus.FIXED, Severity.MEDIUM,
                        "病床管理システムC", "テスト医院",
                        "退院処理をした後も、病棟マップの病床が使用中の表示のまま変わらない。画面を開き直すと空床になる。",
                        "当日に退院予定の入院患者データ（架空）",
                        "Windows 11 / Edge", "高橋", "鈴木"),
                sample("受付画面の入力欄の移動順をテストする",
                        BugType.QA, BugStatus.VERIFIED, Severity.LOW,
                        "受付システムD", "サンプル病院",
                        "Tabキーで入力欄を移動したとき、氏名、生年月日、診療科の順に移動することを確認する。",
                        "初診受付の入力用データ（架空）",
                        "Windows 11 / Chrome", "山田", "高橋"),
                sample("タブレットで問診入力の保存ボタンが隠れる",
                        BugType.DEFECT, BugStatus.ON_HOLD, Severity.MEDIUM,
                        "問診システムE", "テスト医院",
                        "タブレットを横向きにすると、キーボードの表示中に保存ボタンが隠れて押せない。対象端末の方針が決まるまで保留。",
                        "問診の全項目を入力する外来患者データ（架空）",
                        "iPadOS / Safari", "鈴木", "佐藤")));
    }

    // サンプル1件分を組み立てる
    private Bug sample(String title, BugType type, BugStatus status, Severity severity,
            String targetSystem, String facility, String description, String testData,
            String environment, String reporter, String assignee) {
        Bug bug = new Bug();
        bug.setTitle(title);
        bug.setType(type);
        bug.setStatus(status);
        bug.setSeverity(severity);
        bug.setTargetSystem(targetSystem);
        bug.setFacility(facility);
        bug.setDescription(description);
        bug.setTestData(testData);
        bug.setEnvironment(environment);
        bug.setReporter(reporter);
        bug.setAssignee(assignee);
        return bug;
    }
}
