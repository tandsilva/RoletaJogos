/* globals Chart:false */

(() => {
  'use strict'

  // Graphs
  const ctx = document.getElementById('myChart')
  new Chart(ctx, {
    type: 'line',
    data: {
      labels: [
        'Sunday',
        'Monday',
        'Tuesday',
        'Wednesday',
        'Thursday',
        'Friday',
        'Saturday'
      ],
      datasets: [{
        data: [
          15339,
          21345,
          18483,
          24003,
          23489,
          24092,
          12034
        ],
        lineTension: 0,
        backgroundColor: 'transparent',
        borderColor: '#007bff',
        borderWidth: 4,
        pointBackgroundColor: '#007bff'
      }]
    },
    options: {
      plugins: {
        legend: {
          display: false
        },
        tooltip: {
          boxPadding: 3
        }
      }
    }
  })

  // Handle form submission
  const form = document.getElementById('searchForm')
  form.addEventListener('submit', function(event) {
    event.preventDefault()
    const formData = new FormData(form)
    fetch('/search', {
      method: 'POST',
      body: formData
    })
    .then(response => response.json())
    .then(data => {
      const tbody = document.getElementById('statsBody')
      tbody.innerHTML = ''
      const row = document.createElement('tr')
      row.innerHTML = `
        <td>Average</td>
        <td>${data.goals}</td>
        <td>${data.fouls}</td>
        <td>${data.corners}</td>
      `
      tbody.appendChild(row)
    })
    .catch(error => {
      console.error('Error:', error)
      alert('Error fetching statistics')
    })
  })
})()
