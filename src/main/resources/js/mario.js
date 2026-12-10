
const mushroomButton = document.querySelector(".nav-logo-btn");
const marioRunner = document.querySelector(".mario-runner");


if (mushroomButton) {
    mushroomButton.addEventListener("click", startMarioRun);
}


if (marioRunner) {
    marioRunner.addEventListener("animationend", stopMarioRun);
}


function startMarioRun() {
    marioRunner.classList.add("running");
}


function stopMarioRun(event) {
    if (event.animationName === "mario-across") {
        marioRunner.classList.remove("running");
    }
}