package ru.itmo.lab3.web;

import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.enterprise.context.RequestScoped;
import lombok.Getter;
import ru.itmo.lab3.entity.AreaVersion;
import ru.itmo.lab3.service.AreaService;

import java.io.Serializable;

@Named("areaVersionBean")
@RequestScoped
public class AreaVersionBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private AreaService areaService;

    @Getter
    private AreaVersion version;

    @PostConstruct
    public void init() {
        String raw = FacesContext.getCurrentInstance().getExternalContext()
                .getRequestParameterMap().get("versionId");
        if (raw == null || raw.isBlank()) {
            return;
        }
        try {
            version = areaService.findVersion(Long.parseLong(raw));
        } catch (NumberFormatException e) {
            version = null;
        }
    }

    public boolean isFound() {
        return version != null;
    }
}
