/* UC24: Accessible local charts, without a network dependency. Values are VND. */
(function () {
    'use strict';
    window.renderRevenueChart = function (canvas, config) {
        if (!canvas) return;
        var labels = config.data.labels;
        var dataset = config.data.datasets[0];
        var values = dataset.data.map(function (value) { return Number(value) || 0; });
        var colors = ['#2C4A3E', '#C5A880', '#D97706', '#64748B'];
        var legend = document.createElement('div');
        legend.style.cssText = 'display:flex;flex-wrap:wrap;justify-content:center;gap:12px;font:12px Inter,Arial,sans-serif;padding:16px 4px';
        canvas.insertAdjacentElement('afterend', legend);
        labels.forEach(function (label, index) {
            var item = document.createElement('span');
            item.textContent = label + ': ' + Math.round(values[index]).toLocaleString('en-US') + ' VNĐ';
            item.style.color = config.type === 'bar' ? '#4d5744' : colors[index % colors.length];
            legend.appendChild(item);
        });
        canvas.setAttribute('role', 'img');
        canvas.setAttribute('aria-label', labels.map(function (label, index) { return label + ': ' + Math.round(values[index]).toLocaleString('en-US') + ' VNĐ'; }).join('; '));
        function draw() {
            var width = Math.max(240, canvas.parentElement.clientWidth - 48);
            var height = 260, ratio = window.devicePixelRatio || 1;
            canvas.style.width = '100%';
            canvas.style.height = height + 'px';
            canvas.width = width * ratio;
            canvas.height = height * ratio;
            var ctx = canvas.getContext('2d');
            ctx.scale(ratio, ratio);
            ctx.font = '12px Arial';
            var total = values.reduce(function (sum, value) { return sum + Math.max(0, value); }, 0);
            if (!total) {
                ctx.fillStyle = '#f0f1e9';
                ctx.beginPath(); ctx.arc(width / 2, 115, 75, 0, Math.PI * 2); ctx.fill();
                ctx.fillStyle = '#737866'; ctx.textAlign = 'center';
                ctx.fillText('Chưa có doanh thu', width / 2, 120);
                return;
            }
            if (config.type === 'doughnut') {
                var angle = -Math.PI / 2;
                values.forEach(function (value, index) {
                    var next = angle + Math.max(0, value) / total * Math.PI * 2;
                    ctx.beginPath(); ctx.arc(width / 2, 125, 94, angle, next);
                    ctx.arc(width / 2, 125, 60, next, angle, true); ctx.closePath();
                    ctx.fillStyle = colors[index % colors.length]; ctx.fill(); angle = next;
                });
                ctx.fillStyle = '#30392e'; ctx.textAlign = 'center';
                ctx.fillText('VNĐ', width / 2, 130);
            } else {
                var max = Math.max.apply(null, values), left = 100, plotWidth = width - left - 12;
                for (var tick = 0; tick <= 4; tick++) {
                    var y = 220 - tick * 48;
                    ctx.strokeStyle = '#e7e8df'; ctx.beginPath(); ctx.moveTo(left, y); ctx.lineTo(width, y); ctx.stroke();
                    ctx.fillStyle = '#737866'; ctx.textAlign = 'right';
                    ctx.fillText(Math.round(max * tick / 4).toLocaleString('en-US'), left - 8, y + 4);
                }
                var step = plotWidth / values.length;
                values.forEach(function (value, index) {
                    var barHeight = Math.max(0, value) / max * 192;
                    ctx.fillStyle = '#C5A880';
                    ctx.fillRect(left + index * step + step * .15, 220 - barHeight, step * .7, barHeight);
                    if (index % Math.max(1, Math.ceil(values.length / 6)) === 0) {
                        ctx.fillStyle = '#737866'; ctx.textAlign = 'center';
                        ctx.fillText(labels[index], left + (index + .5) * step, 244);
                    }
                });
            }
        }
        draw();
        window.addEventListener('resize', draw);
    };
}());
