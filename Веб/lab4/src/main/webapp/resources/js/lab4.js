"use strict";

const confirmDialog = document.querySelector("#confirm");
document.querySelector("#clear")?.addEventListener("click", () => confirmDialog.showModal());
document.querySelector("#cancel")?.addEventListener("click", () => confirmDialog.close());

const svgMap = document.querySelector("#map");
if (svgMap) drawMap(svgMap);

function drawMap(svg) {
    const radius = Number(svg.dataset.r);
    const versionElements = [...document.querySelectorAll(".legend strong")];
    const axisLimit = Math.ceil(Math.max(5, ...versionElements.map(({dataset: version}) =>
        Math.max(Math.abs(version.x), Math.abs(version.y)) + Math.SQRT2 * radius)));
    const scale = 284 / axisLimit;

    const toScreenX = x => 320 + x * scale;
    const toScreenY = y => 320 - y * scale;

    function addSvgElement(tagName, attributes, text) {
        const element = document.createElementNS(svg.namespaceURI, tagName);
        for (const [name, value] of Object.entries(attributes)) {
            element.setAttribute(name, value);
        }
        if (text !== undefined) element.textContent = text;
        svg.append(element);
        return element;
    }

    const gridStep = Math.ceil(axisLimit / 7);
    for (let coordinate = -Math.floor(axisLimit / gridStep) * gridStep;
         coordinate <= axisLimit; coordinate += gridStep) {
        addSvgElement("path", {
            d: "M" + toScreenX(coordinate) + " 26 V614 M26 " + toScreenY(coordinate) + " H614",
            stroke: "#dce4ef"
        });
        addSvgElement("text", {x: toScreenX(coordinate) - 5, y: 338, "text-anchor": "end"}, coordinate);
        if (coordinate !== 0) {
            addSvgElement("text", {x: 312, y: toScreenY(coordinate) - 4, "text-anchor": "end"}, coordinate);
        }
    }

    addSvgElement("path", {
        d: "M22 320 H618 l-8 -4 m8 4 l-8 4 M320 618 V22 l-4 8 m4 -8 l4 8",
        stroke: "#45566e", fill: "none"
    });
    addSvgElement("text", {x: 621, y: 315}, "X");
    addSvgElement("text", {x: 329, y: 24}, "Y");
    
    versionElements.forEach(({dataset: version, className}, index) => {
        addSvgElement("path", {
            d: "M-1 0 V1 H0 V.5 L.5 0 H0 V-1 A1 1 0 0 0 -1 0 Z",
            transform: "translate(" + toScreenX(version.x) + " " + toScreenY(version.y) + ")"
                + " scale(" + scale + " " + (-scale) + ")"
                + " rotate(" + version.angle + ") scale(" + radius + ")",
            class: className, fill: "currentColor", "fill-opacity": ".085", stroke: "currentColor",
            "vector-effect": "non-scaling-stroke", "stroke-width": 2.5,
            "stroke-dasharray": index === 0 ? "none" : "7 4"
        });
    });

    const selectionRing = addSvgElement("circle", {
        r: 10, stroke: "#142338", "stroke-width": 3, fill: "none", visibility: "hidden"
    });
    let selectedRow;
    const markerSize = Math.min(5, scale * .15);

    for (const row of document.querySelectorAll("tr[data-x]")) {
        const screenX = toScreenX(row.dataset.x);
        const screenY = toScreenY(row.dataset.y);
        const marker = addSvgElement("rect", {
            x: screenX - markerSize, y: screenY - markerSize,
            width: 2 * markerSize, height: 2 * markerSize,
            class: row.className, fill: "currentColor", stroke: "white", "stroke-width": .6,
            rx: row.classList.contains("miss-to-hit") ? markerSize : 0,
            transform: "rotate(45 " + screenX + " " + screenY + ")"
        });

        const selectPoint = () => {
            selectedRow?.classList.remove("selected");
            selectedRow = row;
            row.classList.add("selected");
            selectionRing.setAttribute("visibility", "visible");
            selectionRing.setAttribute("cx", screenX);
            selectionRing.setAttribute("cy", screenY);
        };

        marker.onclick = selectPoint;
        row.onclick = selectPoint;
        row.onkeydown = event => {
            if (event.key === "Enter" || event.key === " ") {
                event.preventDefault();
                selectPoint();
            }
        };
    }
}
