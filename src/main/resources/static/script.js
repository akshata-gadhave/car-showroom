fetch("/cars/stats")
    .then(res => res.json())
    .then(data => {
        document.getElementById("stock").innerText = data.totalStock;
        document.getElementById("sold").innerText = data.soldCars;
        document.getElementById("profit").innerText = "₹ " + data.profit.toFixed(0);
        document.getElementById("loss").innerText = "₹ " + data.loss.toFixed(0);
    });
