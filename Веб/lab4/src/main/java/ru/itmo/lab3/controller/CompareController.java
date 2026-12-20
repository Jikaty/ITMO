package ru.itmo.lab3.controller;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import ru.itmo.lab3.auth.Security;
import ru.itmo.lab3.auth.SessionUser;
import ru.itmo.lab3.dto.CompareForm;
import ru.itmo.lab3.entity.AreaVersion;
import ru.itmo.lab3.entity.Report;
import ru.itmo.lab3.repository.ReportRepository;
import ru.itmo.lab3.service.AreaService;
import ru.itmo.lab3.service.CompareService;

import java.util.List;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class CompareController {

    private static final String ASSET_VERSION = UUID.randomUUID().toString();

    private final AreaService areaService;
    private final ReportRepository reportRepository;
    private final CompareService compareService;

    @ModelAttribute("assetVersion")
    public String assetVersion() {
        return ASSET_VERSION;
    }

    @ModelAttribute("user")
    public SessionUser currentUser(HttpServletRequest request) {
        return Security.sessionUser(request);
    }

    @GetMapping({"", "/"})
    public String showReports(HttpServletRequest request, Model model) {
        long ownerId = currentUser(request).getId();
        var reports = reportRepository.findAllByOwner(ownerId);
        var statistics = compareService.countStatistics(reports);

        model.addAttribute("reports", reports);
        model.addAttribute("totalPointCount", statistics.totalPointCount());
        model.addAttribute("missToHitCount", statistics.missToHitCount());
        model.addAttribute("hitToMissCount", statistics.hitToMissCount());
        model.addAttribute("lastClearDate", reportRepository.getLastClearDate(ownerId));
        return "reports";
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request) {
        request.getSession().invalidate();
        return "redirect:/login.xhtml";
    }

    @PostMapping("/clear")
    public String clearReports(HttpServletRequest request) {
        reportRepository.clearReports(currentUser(request).getId());
        return "redirect:/lab4/";
    }

    private String showComparePage(Model model) {
        model.addAttribute("publishedVersions", areaService.getPublishedVersions());
        model.addAttribute("allowedRadius", List.of(1.0, 1.5, 2.0, 2.5, 3.0));
        return "compare";
    }

    @GetMapping("/compare")
    public String showCompareForm(@ModelAttribute("form") CompareForm form, Model model) {
        form.setRadius(2.0);
        return showComparePage(model);
    }

    @PostMapping("/compare")
    public String compareAndSave(@Valid @ModelAttribute("form") CompareForm form,
                                 BindingResult errors, HttpServletRequest request, Model model) {
        if (errors.hasErrors()) {
            return showComparePage(model);
        }

        AreaVersion versionA = areaService.findVersion(form.getVersionAId());
        AreaVersion versionB = areaService.findVersion(form.getVersionBId());

        if (versionA == null || versionB == null || form.getVersionAId().equals(form.getVersionBId())) {
            errors.reject("versions", "Выберите две разные опубликованные версии.");
            return showComparePage(model);
        }

        long ownerId = currentUser(request).getId();
        Report report = compareService.compare(ownerId, versionA, versionB, form.getRadius());
        long reportId = reportRepository.save(report);
        return "redirect:/lab4/reports/" + reportId;
    }

    @GetMapping("/reports/{id}")
    public String openReport(@PathVariable("id") long reportId, HttpServletRequest request, Model model) {
        Report report = reportRepository.findByOwnerAndId(currentUser(request).getId(), reportId);
        if (report == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        var form = new CompareForm();
        form.setVersionAId(report.getVersionA().getId());
        form.setVersionBId(report.getVersionB().getId());
        form.setRadius(report.getRadius());

        model.addAttribute("form", form);
        model.addAttribute("report", report);
        return showComparePage(model);
    }



}
