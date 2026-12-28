package com.example.bugtracker;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/bugs")
public class BugController {

    private final BugRepository bugRepository;

    public BugController(BugRepository bugRepository) {
        this.bugRepository = bugRepository;
    }

    // 画面から受け取る項目を限定する(statusは受け取らない)
    @InitBinder("bug")
    public void initBinder(WebDataBinder binder) {
        binder.setAllowedFields("title", "type", "severity", "targetSystem", "facility",
                "description", "testData", "environment", "reporter", "assignee");
    }

    @GetMapping
    public String list(Model model) {
        Sort newestFirst = Sort.by(Sort.Direction.DESC, "createdAt", "id");
        model.addAttribute("bugs", bugRepository.findAll(newestFirst));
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
        bugRepository.save(bug);
        return "redirect:/bugs";
    }

    private void addChoices(Model model) {
        model.addAttribute("types", BugType.values());
        model.addAttribute("severities", Severity.values());
    }
}
