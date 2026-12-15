/*
   Licensed to the Apache Software Foundation (ASF) under one or more
   contributor license agreements.  See the NOTICE file distributed with
   this work for additional information regarding copyright ownership.
   The ASF licenses this file to You under the Apache License, Version 2.0
   (the "License"); you may not use this file except in compliance with
   the License.  You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.
*/
var showControllersOnly = false;
var seriesFilter = "";
var filtersOnlySampleSeries = true;

/*
 * Add header in statistics table to group metrics by category
 * format
 *
 */
function summaryTableHeader(header) {
    var newRow = header.insertRow(-1);
    newRow.className = "tablesorter-no-sort";
    var cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 1;
    cell.innerHTML = "Requests";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 3;
    cell.innerHTML = "Executions";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 7;
    cell.innerHTML = "Response Times (ms)";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 1;
    cell.innerHTML = "Throughput";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 2;
    cell.innerHTML = "Network (KB/sec)";
    newRow.appendChild(cell);
}

/*
 * Populates the table identified by id parameter with the specified data and
 * format
 *
 */
function createTable(table, info, formatter, defaultSorts, seriesIndex, headerCreator) {
    var tableRef = table[0];

    // Create header and populate it with data.titles array
    var header = tableRef.createTHead();

    // Call callback is available
    if(headerCreator) {
        headerCreator(header);
    }

    var newRow = header.insertRow(-1);
    for (var index = 0; index < info.titles.length; index++) {
        var cell = document.createElement('th');
        cell.innerHTML = info.titles[index];
        newRow.appendChild(cell);
    }

    var tBody;

    // Create overall body if defined
    if(info.overall){
        tBody = document.createElement('tbody');
        tBody.className = "tablesorter-no-sort";
        tableRef.appendChild(tBody);
        var newRow = tBody.insertRow(-1);
        var data = info.overall.data;
        for(var index=0;index < data.length; index++){
            var cell = newRow.insertCell(-1);
            cell.innerHTML = formatter ? formatter(index, data[index]): data[index];
        }
    }

    // Create regular body
    tBody = document.createElement('tbody');
    tableRef.appendChild(tBody);

    var regexp;
    if(seriesFilter) {
        regexp = new RegExp(seriesFilter, 'i');
    }
    // Populate body with data.items array
    for(var index=0; index < info.items.length; index++){
        var item = info.items[index];
        if((!regexp || filtersOnlySampleSeries && !info.supportsControllersDiscrimination || regexp.test(item.data[seriesIndex]))
                &&
                (!showControllersOnly || !info.supportsControllersDiscrimination || item.isController)){
            if(item.data.length > 0) {
                var newRow = tBody.insertRow(-1);
                for(var col=0; col < item.data.length; col++){
                    var cell = newRow.insertCell(-1);
                    cell.innerHTML = formatter ? formatter(col, item.data[col]) : item.data[col];
                }
            }
        }
    }

    // Add support of columns sort
    table.tablesorter({sortList : defaultSorts});
}

$(document).ready(function() {

    // Customize table sorter default options
    $.extend( $.tablesorter.defaults, {
        theme: 'blue',
        cssInfoBlock: "tablesorter-no-sort",
        widthFixed: true,
        widgets: ['zebra']
    });

    var data = {"OkPercent": 98.06999962884608, "KoPercent": 1.9300003711539175};
    var dataset = [
        {
            "label" : "FAIL",
            "data" : data.KoPercent,
            "color" : "#FF6347"
        },
        {
            "label" : "PASS",
            "data" : data.OkPercent,
            "color" : "#9ACD32"
        }];
    $.plot($("#flot-requests-summary"), dataset, {
        series : {
            pie : {
                show : true,
                radius : 1,
                label : {
                    show : true,
                    radius : 3 / 4,
                    formatter : function(label, series) {
                        return '<div style="font-size:8pt;text-align:center;padding:2px;color:white;">'
                            + label
                            + '<br/>'
                            + Math.round10(series.percent, -2)
                            + '%</div>';
                    },
                    background : {
                        opacity : 0.5,
                        color : '#000'
                    }
                }
            }
        },
        legend : {
            show : true
        }
    });

    // Creates APDEX table
    createTable($("#apdexTable"), {"supportsControllersDiscrimination": true, "overall": {"data": [0.9806999962884608, 500, 1500, "Total"], "isController": false}, "titles": ["Apdex", "T (Toleration threshold)", "F (Frustration threshold)", "Label"], "items": [{"data": [0.0, 500, 1500, "K2 Ortak hesap işlem geçmişi + tutarlılık"], "isController": false}, {"data": [0.0, 500, 1500, "K4 Hesap B bakiyesi + toplam kontrolü"], "isController": false}, {"data": [1.0, 500, 1500, "A2 Bakiye sorgula"], "isController": false}, {"data": [0.9606110528680545, 500, 1500, "B2 Transfer B -> A (1 TL)"], "isController": false}, {"data": [1.0, 500, 1500, "Transfer hesabı B aç (10000)"], "isController": false}, {"data": [1.0, 500, 1500, "Transfer hesabı A aç (10000)"], "isController": false}, {"data": [1.0, 500, 1500, "K1 Ortak hesap bakiyesi"], "isController": false}, {"data": [1.0, 500, 1500, "Ortak hesap aç (bakiye 0)"], "isController": false}, {"data": [1.0, 500, 1500, "K3 Hesap A bakiyesi"], "isController": false}, {"data": [0.9619459782122072, 500, 1500, "B1 Transfer A -> B (1 TL)"], "isController": false}, {"data": [1.0, 500, 1500, "A1 Para yatır (10 TL)"], "isController": false}]}, function(index, item){
        switch(index){
            case 0:
                item = item.toFixed(3);
                break;
            case 1:
            case 2:
                item = formatDuration(item);
                break;
        }
        return item;
    }, [[0, 0]], 3);

    // Create statistics table
    createTable($("#statisticsTable"), {"supportsControllersDiscrimination": true, "overall": {"data": ["Total", 26943, 520, 1.9300003711539175, 95.81780054188502, 85, 345, 93.0, 103.0, 110.0, 159.0, 220.65616196029615, 192.6904715959346, 48.97886739992138], "isController": false}, "titles": ["Label", "#Samples", "FAIL", "Error %", "Average", "Min", "Max", "Median", "90th pct", "95th pct", "99th pct", "Transactions/s", "Received", "Sent"], "items": [{"data": ["K2 Ortak hesap işlem geçmişi + tutarlılık", 1, 1, 100.0, 277.0, 277, 277, 277.0, 277.0, 277.0, 277.0, 3.6101083032490977, 4430.995459160649, 0.6522168321299638], "isController": false}, {"data": ["K4 Hesap B bakiyesi + toplam kontrolü", 1, 1, 100.0, 90.0, 90, 90, 90.0, 90.0, 90.0, 90.0, 11.11111111111111, 9.78732638888889, 1.8663194444444444], "isController": false}, {"data": ["A2 Bakiye sorgula", 6764, 0, 0.0, 92.71717918391477, 85, 170, 91.0, 99.0, 104.0, 119.0, 113.4537647394287, 99.72434660615744, 19.056687046075915], "isController": false}, {"data": ["B2 Transfer B -> A (1 TL)", 6677, 263, 3.9388947131945486, 97.61045379661525, 85, 285, 94.0, 105.0, 115.0, 177.0, 111.90815385904635, 86.64969582774658, 28.52346499727646], "isController": false}, {"data": ["Transfer hesabı B aç (10000)", 1, 0, 0.0, 105.0, 105, 105, 105.0, 105.0, 105.0, 105.0, 9.523809523809526, 8.472842261904763, 2.408854166666667], "isController": false}, {"data": ["Transfer hesabı A aç (10000)", 1, 0, 0.0, 97.0, 97, 97, 97.0, 97.0, 97.0, 97.0, 10.309278350515465, 9.151498067010309, 2.6075225515463916], "isController": false}, {"data": ["K1 Ortak hesap bakiyesi", 1, 0, 0.0, 112.0, 112, 112, 112.0, 112.0, 112.0, 112.0, 8.928571428571429, 7.847377232142857, 1.4997209821428572], "isController": false}, {"data": ["Ortak hesap aç (bakiye 0)", 1, 0, 0.0, 345.0, 345, 345, 345.0, 345.0, 345.0, 345.0, 2.898550724637681, 2.573029891304348, 0.7331295289855073], "isController": false}, {"data": ["K3 Hesap A bakiyesi", 1, 0, 0.0, 92.0, 92, 92, 92.0, 92.0, 92.0, 92.0, 10.869565217391305, 9.542713994565217, 1.8257472826086958], "isController": false}, {"data": ["B1 Transfer A -> B (1 TL)", 6701, 255, 3.805402178779287, 97.84226234890338, 85, 285, 94.0, 106.0, 115.0, 175.0, 111.72988745310546, 86.50280715923301, 28.47802795435598], "isController": false}, {"data": ["A1 Para yatır (10 TL)", 6794, 0, 0.0, 95.08036502796601, 85, 208, 93.0, 104.0, 110.25, 127.0, 113.2465454303002, 99.88103755333955, 23.88794317670395], "isController": false}]}, function(index, item){
        switch(index){
            // Errors pct
            case 3:
                item = item.toFixed(2) + '%';
                break;
            // Mean
            case 4:
            // Mean
            case 7:
            // Median
            case 8:
            // Percentile 1
            case 9:
            // Percentile 2
            case 10:
            // Percentile 3
            case 11:
            // Throughput
            case 12:
            // Kbytes/s
            case 13:
            // Sent Kbytes/s
                item = item.toFixed(2);
                break;
        }
        return item;
    }, [[0, 0]], 0, summaryTableHeader);

    // Create error table
    createTable($("#errorsTable"), {"supportsControllersDiscrimination": false, "titles": ["Type of error", "Number of errors", "% in errors", "% in all samples"], "items": [{"data": ["TUTARSIZLIK (G-5 atomiklik?) Senaryo B: 200 donen transfer=12860, A=9979.0, B=9961.0, A+B=19940.0 (beklenen 20000)", 1, 0.19230769230769232, 0.0037115391752959954], "isController": false}, {"data": ["500/Internal Server Error", 518, 99.61538461538461, 1.9225772928033256], "isController": false}, {"data": ["TUTARSIZLIK (kayip guncelleme?) Senaryo A: 200 donen yatirma=6794, beklenen bakiye=67940, gercek bakiye=43910.0, SUCCESS kayit sayisi=6794, kayit toplami=67940.0", 1, 0.19230769230769232, 0.0037115391752959954], "isController": false}]}, function(index, item){
        switch(index){
            case 2:
            case 3:
                item = item.toFixed(2) + '%';
                break;
        }
        return item;
    }, [[1, 1]]);

        // Create top5 errors by sampler
    createTable($("#top5ErrorsBySamplerTable"), {"supportsControllersDiscrimination": false, "overall": {"data": ["Total", 26943, 520, "500/Internal Server Error", 518, "TUTARSIZLIK (G-5 atomiklik?) Senaryo B: 200 donen transfer=12860, A=9979.0, B=9961.0, A+B=19940.0 (beklenen 20000)", 1, "TUTARSIZLIK (kayip guncelleme?) Senaryo A: 200 donen yatirma=6794, beklenen bakiye=67940, gercek bakiye=43910.0, SUCCESS kayit sayisi=6794, kayit toplami=67940.0", 1, "", "", "", ""], "isController": false}, "titles": ["Sample", "#Samples", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors"], "items": [{"data": ["K2 Ortak hesap işlem geçmişi + tutarlılık", 1, 1, "TUTARSIZLIK (kayip guncelleme?) Senaryo A: 200 donen yatirma=6794, beklenen bakiye=67940, gercek bakiye=43910.0, SUCCESS kayit sayisi=6794, kayit toplami=67940.0", 1, "", "", "", "", "", "", "", ""], "isController": false}, {"data": ["K4 Hesap B bakiyesi + toplam kontrolü", 1, 1, "TUTARSIZLIK (G-5 atomiklik?) Senaryo B: 200 donen transfer=12860, A=9979.0, B=9961.0, A+B=19940.0 (beklenen 20000)", 1, "", "", "", "", "", "", "", ""], "isController": false}, {"data": [], "isController": false}, {"data": ["B2 Transfer B -> A (1 TL)", 6677, 263, "500/Internal Server Error", 263, "", "", "", "", "", "", "", ""], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": ["B1 Transfer A -> B (1 TL)", 6701, 255, "500/Internal Server Error", 255, "", "", "", "", "", "", "", ""], "isController": false}, {"data": [], "isController": false}]}, function(index, item){
        return item;
    }, [[0, 0]], 0);

});
