// ---------------- LUDO GAME ENGINE ---------------- //

let diceValue = 0;
let currentPlayer = 1;
let tokens = {
    1: ["g1", "g2", "g3", "g4"],
    2: ["y1", "y2", "y3", "y4"]
};

let tokenPositions = {
    g1: -1, g2: -1, g3: -1, g4: -1,
    y1: -1, y2: -1, y3: -1, y4: -1
};

const startCells = {
    1: 1,
    2: 27
};

const finalEntry = {
    1: 51,
    2: 25
};

const safeCells = [1, 9, 14, 22, 27, 35, 40, 48];

const boardCells = document.getElementById("cells");

// ---------------- CREATE 52 BOARD CELLS ---------------- //

let cellArr = [];
for (let i = 0; i < 52; i++) {
    let c = document.createElement("div");
    c.className = "cell";
    c.setAttribute("data-id", i);
    boardCells.appendChild(c);
    cellArr.push(c);
}

// ---------------- DICE ROLL ---------------- //

document.getElementById("roll-btn").addEventListener("click", () => {
    diceValue = Math.floor(Math.random() * 6) + 1;
    document.getElementById("dice").innerText = diceValue;

    enableMovableTokens();
});

// ---------------- ENABLE TOKENS THAT CAN MOVE ---------------- //

function enableMovableTokens() {
    let arr = tokens[currentPlayer];

    arr.forEach(id => {
        let el = document.querySelector("." + id);
        el.style.outline = "none";

        el.onclick = () => { };
    });

    arr.forEach(id => {
        let pos = tokenPositions[id];
        let el = document.querySelector("." + id);

        // Token is inside home
        if (pos === -1) {
            if (diceValue === 6) {
                el.style.outline = "3px solid white";
                el.onclick = () => moveFromHome(id);
            }
        } else {
            // Normal move
            el.style.outline = "3px solid white";
            el.onclick = () => moveToken(id);
        }
    });
}

// ---------------- MOVE FROM HOME ---------------- //

function moveFromHome(id) {
    tokenPositions[id] = startCells[currentPlayer];
    placeToken(id);
    afterMove();
}

// ---------------- NORMAL MOVE ---------------- //

function moveToken(id) {
    let pos = tokenPositions[id];
    let newPos = pos + diceValue;

    if (newPos > 51) newPos -= 52;

    tokenPositions[id] = newPos;

    // Kill other player token
    checkKill(id);

    placeToken(id);
    afterMove();
}

// ---------------- PLACE TOKEN ON BOARD ---------------- //

function placeToken(id) {
    let pos = tokenPositions[id];

    let el = document.querySelector("." + id);

    if (pos === -1) return;

    let target = cellArr[pos];
    target.appendChild(el);
}

// ---------------- CHECK KILL LOGIC ---------------- //

function checkKill(id) {
    let myPos = tokenPositions[id];

    if (safeCells.includes(myPos)) return;

    let enemy = currentPlayer === 1 ? tokens[2] : tokens[1];

    enemy.forEach(eid => {
        if (tokenPositions[eid] === myPos) {
            tokenPositions[eid] = -1;
            resetTokenHome(eid);
        }
    });
}

function resetTokenHome(eid) {
    let home;

    if (eid.startsWith("g")) home = document.querySelector(".green-home");
    else home = document.querySelector(".yellow-home");

    home.appendChild(document.querySelector("." + eid));
}

// ---------------- SWITCH TURN ---------------- //

function afterMove() {
    if (diceValue !== 6) {
        currentPlayer = currentPlayer === 1 ? 2 : 1;
    }

    document.getElementById("turn-indicator").innerText =
        currentPlayer === 1 ? "Player 1 Turn" : "Player 2 Turn";
}

// ---------------- GAME END CHECK ---------------- //

function checkWinner() {
    let allHome = tokens[currentPlayer].every(id => tokenPositions[id] === 100);

    if (allHome) {
        document.getElementById("winner-text").style.display = "block";
        document.getElementById("winner-text").innerText =
            `Player ${currentPlayer} Wins!`;
    }
}