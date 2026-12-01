document.addEventListener("DOMContentLoaded", () => {
    //Check whether the browser supports custom dialogs
    if (typeof HTMLDialogElement === "undefined" ||
        typeof HTMLDialogElement.prototype.showModal !== "function") {
        return;
    }
    //Create our elegant confirmation popup
    const confirmationDialog = document.createElement("dialog");
    confirmationDialog.className = "society-dialog";
    confirmationDialog.setAttribute("aria-labelledby", "confirmation-title");
    confirmationDialog.innerHTML = `
        <p class="eyebrow">A Moment of Reflection</p>
        <h2 id="confirmation-title">Are You Quite Certain?</h2>
        <p id="confirmation-message"></p>
        <p class="dialog-tagline">
            Some decisions deserve a second thought.
        </p>
        <form method="dialog" class="dialog-actions">
            <button value="cancel" class="dialog-cancel" autofocus>
                On Second Thought
            </button>
            <button value="confirm">
                Quite Certain
            </button>
        </form>
    `;
    document.body.appendChild(confirmationDialog);
    let pendingForm = null;
    const confirmedForms = new WeakSet();
    //Intercept forms requiring confirmation
    document.querySelectorAll("form[data-confirm]").forEach(form => {
        form.dataset.customConfirm = "true";
        form.addEventListener("submit", event => {
            if (confirmedForms.has(form)) {
                confirmedForms.delete(form);
                return;
            }
            event.preventDefault();
            pendingForm = form;
            confirmationDialog.returnValue = "cancel";
            document.getElementById("confirmation-message").textContent =
                form.dataset.confirm;
            confirmationDialog.showModal();
        });
    });
    //Complete the operation only after confirmation
    confirmationDialog.addEventListener("close", () => {
        const form = pendingForm;
        pendingForm = null;
        if (confirmationDialog.returnValue === "confirm" && form) {
            confirmedForms.add(form);
            form.requestSubmit();
            confirmedForms.delete(form);
        }
    });
    //Display success and error messages in an elegant popup
    const feedback = document.querySelector(".feedback-message");
    if (feedback) {
        const feedbackDialog = document.createElement("dialog");
        feedbackDialog.className = "society-dialog";
        feedbackDialog.setAttribute("aria-label", "Correspondence from the Society");
        const message = feedback.cloneNode(true);
        feedbackDialog.appendChild(message);
        const actions = document.createElement("form");
        actions.method = "dialog";
        actions.className = "dialog-actions";
        const closeButton = document.createElement("button");
        closeButton.textContent = feedback.classList.contains("feedback-success")
            ? "How Delightful"
            : "How Unfortunate";
        closeButton.autofocus = true;
        actions.appendChild(closeButton);
        feedbackDialog.appendChild(actions);
        document.body.appendChild(feedbackDialog);
        feedbackDialog.showModal();
        feedback.hidden = true;
    }
});