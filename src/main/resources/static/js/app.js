document.addEventListener("click", event => {
    const button = event.target.closest(".attendance-choice");
    if (!button) return;

    const controls = button.closest(".attendance-controls");
    const presenceInput = controls.querySelector(".attendance-presence");
    const present = button.classList.contains("present-choice");
    presenceInput.checked = present;

    controls.querySelectorAll(".attendance-choice").forEach(choice => {
        const active = choice === button;
        choice.classList.toggle("active", active);
        choice.setAttribute("aria-pressed", String(active));
    });
});
