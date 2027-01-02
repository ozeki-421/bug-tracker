package com.example.bugtracker;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/bugs")
public class BugController {

    private final BugRepository bugRepository;

    public BugController(BugRepository bugRepository) {
        this.bugRepository = bugRepository;
    }

    // 画面から受け取る項目を限定する(id・登録日・更新日は受け取らない)
    @InitBinder("bug")
    public void initBinder(WebDataBinder binder) {
        binder.setAllowedFields("title", "type", "status", "severity", "targetSystem", "facility",
                "description", "testData", "environment", "reporter", "assignee");
    }

    @GetMapping
    public String list(@RequestParam(required = false) BugStatus status,
            @RequestParam(defaultValue = "") String keyword, Model model) {
        Sort newestFirst = Sort.by(Sort.Direction.DESC, "createdAt", "id");
        String word = keyword.strip(); // 前後の空白は無視する
        model.addAttribute("bugs", bugRepository.search(status, word, newestFirst));
        model.addAttribute("keyword", word);

        // ステータスの定義順に件数を入れる
        Map<BugStatus, Long> statusCounts = new LinkedHashMap<>();
        for (BugStatus s : BugStatus.values()) {
            statusCounts.put(s, bugRepository.countByStatus(s));
        }
        model.addAttribute("statusCounts", statusCounts);
        model.addAttribute("totalCount", bugRepository.count());
        model.addAttribute("selectedStatus", status);
        return "bugs/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("bug", new Bug());
        addChoices(model);
        return "bugs/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("bug") Bug bug, BindingResult result, Model model) {
        if (result.hasErrors()) {
            addChoices(model);
            return "bugs/form";
        }
        bug.setStatus(BugStatus.NEW); // 登録時は「新規」で固定
        bugRepository.save(bug);
        return "redirect:/bugs";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("bug", findBug(id));
        return "bugs/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("bug", findBug(id));
        model.addAttribute("id", id);
        addChoices(model);
        return "bugs/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("bug") Bug form,
            BindingResult result, Model model) {
        Bug bug = findBug(id);
        if (form.getStatus() == null) {
            result.rejectValue("status", "required", "ステータスを選択してください");
        }
        if (result.hasErrors()) {
            model.addAttribute("id", id);
            addChoices(model);
            return "bugs/edit";
        }
        bug.setTitle(form.getTitle());
        bug.setType(form.getType());
        bug.setStatus(form.getStatus());
        bug.setSeverity(form.getSeverity());
        bug.setTargetSystem(form.getTargetSystem());
        bug.setFacility(form.getFacility());
        bug.setDescription(form.getDescription());
        bug.setTestData(form.getTestData());
        bug.setEnvironment(form.getEnvironment());
        bug.setReporter(form.getReporter());
        bug.setAssignee(form.getAssignee());
        bugRepository.save(bug);
        return "redirect:/bugs/" + id;
    }

    // 該当するidがなければ404にする
    private Bug findBug(Long id) {
        return bugRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void addChoices(Model model) {
        model.addAttribute("types", BugType.values());
        model.addAttribute("severities", Severity.values());
        model.addAttribute("statuses", BugStatus.values());
    }
}
