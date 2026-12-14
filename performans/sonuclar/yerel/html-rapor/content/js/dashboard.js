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

    var data = {"OkPercent": 93.23488602576809, "KoPercent": 6.765113974231912};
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
    createTable($("#apdexTable"), {"supportsControllersDiscrimination": true, "overall": {"data": [0.9323488602576808, 500, 1500, "Total"], "isController": false}, "titles": ["Apdex", "T (Toleration threshold)", "F (Frustration threshold)", "Label"], "items": [{"data": [0.0, 500, 1500, "K2 Ortak hesap işlem geçmişi + tutarlılık"], "isController": false}, {"data": [0.0, 500, 1500, "K4 Hesap B bakiyesi + toplam kontrolü"], "isController": false}, {"data": [1.0, 500, 1500, "A2 Bakiye sorgula"], "isController": false}, {"data": [0.8659744788777047, 500, 1500, "B2 Transfer B -> A (1 TL)"], "isController": false}, {"data": [1.0, 500, 1500, "Transfer hesabı B aç (10000)"], "isController": false}, {"data": [1.0, 500, 1500, "Transfer hesabı A aç (10000)"], "isController": false}, {"data": [1.0, 500, 1500, "K1 Ortak hesap bakiyesi"], "isController": false}, {"data": [1.0, 500, 1500, "Ortak hesap aç (bakiye 0)"], "isController": false}, {"data": [1.0, 500, 1500, "K3 Hesap A bakiyesi"], "isController": false}, {"data": [0.8639924044623783, 500, 1500, "B1 Transfer A -> B (1 TL)"], "isController": false}, {"data": [0.9999206664022213, 500, 1500, "A1 Para yatır (10 TL)"], "isController": false}]}, function(index, item){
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
    createTable($("#statisticsTable"), {"supportsControllersDiscrimination": true, "overall": {"data": ["Total", 50450, 3413, 6.765113974231912, 3.1565906838454114, 0, 164, 3.0, 6.0, 7.0, 8.0, 416.037868104863, 153.1707956698457, 81.07450657352202], "isController": false}, "titles": ["Label", "#Samples", "FAIL", "Error %", "Average", "Min", "Max", "Median", "90th pct", "95th pct", "99th pct", "Transactions/s", "Received", "Sent"], "items": [{"data": ["K2 Ortak hesap işlem geçmişi + tutarlılık", 1, 1, 100.0, 164.0, 164, 164, 164.0, 164.0, 164.0, 164.0, 6.097560975609756, 14017.512623856706, 0.9348799542682926], "isController": false}, {"data": ["K4 Hesap B bakiyesi + toplam kontrolü", 1, 1, 100.0, 1.0, 1, 1, 1.0, 1.0, 1.0, 1.0, 1000.0, 371.09375, 140.625], "isController": false}, {"data": ["A2 Bakiye sorgula", 12582, 0, 0.0, 1.94706723891273, 0, 30, 2.0, 3.0, 4.0, 6.0, 210.64086251925266, 78.79828729784705, 29.621371291769908], "isController": false}, {"data": ["B2 Transfer B -> A (1 TL)", 12617, 1691, 13.402552112229532, 3.676943805976078, 1, 18, 3.0, 6.0, 7.0, 8.0, 211.02191001839773, 57.06100910478341, 48.01572757254558], "isController": false}, {"data": ["Transfer hesabı B aç (10000)", 1, 0, 0.0, 2.0, 2, 2, 2.0, 2.0, 2.0, 2.0, 500.0, 186.5234375, 112.79296875], "isController": false}, {"data": ["Transfer hesabı A aç (10000)", 1, 0, 0.0, 2.0, 2, 2, 2.0, 2.0, 2.0, 2.0, 500.0, 186.5234375, 112.79296875], "isController": false}, {"data": ["K1 Ortak hesap bakiyesi", 1, 0, 0.0, 2.0, 2, 2, 2.0, 2.0, 2.0, 2.0, 500.0, 187.5, 70.3125], "isController": false}, {"data": ["Ortak hesap aç (bakiye 0)", 1, 0, 0.0, 44.0, 44, 44, 44.0, 44.0, 44.0, 44.0, 22.727272727272727, 8.478338068181818, 5.126953125], "isController": false}, {"data": ["K3 Hesap A bakiyesi", 1, 0, 0.0, 1.0, 1, 1, 1.0, 1.0, 1.0, 1.0, 1000.0, 370.1171875, 140.625], "isController": false}, {"data": ["B1 Transfer A -> B (1 TL)", 12639, 1719, 13.600759553762165, 3.684468707967394, 1, 16, 3.0, 6.0, 7.0, 8.0, 211.01223767467485, 57.07670889714844, 48.0135267365227], "isController": false}, {"data": ["A1 Para yatır (10 TL)", 12605, 1, 0.007933359777865925, 3.298373661245535, 1, 31, 3.0, 5.0, 6.0, 7.0, 210.41298033585952, 79.05154925007511, 38.62744341134444], "isController": false}]}, function(index, item){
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
    createTable($("#errorsTable"), {"supportsControllersDiscrimination": false, "titles": ["Type of error", "Number of errors", "% in errors", "% in all samples"], "items": [{"data": ["Non HTTP response code: java.net.BindException/Non HTTP response message: Address already in use: getsockopt", 1, 0.02929973630237328, 0.0019821605550049554], "isController": false}, {"data": ["500", 3410, 99.91210079109288, 6.759167492566898], "isController": false}, {"data": ["TUTARSIZLIK (G-5 atomiklik?) Senaryo B: 200 donen transfer=21846, A=9962.0, B=10026.0, A+B=19988.0 (beklenen 20000)", 1, 0.02929973630237328, 0.0019821605550049554], "isController": false}, {"data": ["TUTARSIZLIK (kayip guncelleme?) Senaryo A: 200 donen yatirma=12604, beklenen bakiye=126040, gercek bakiye=28140.0, SUCCESS kayit sayisi=12604, kayit toplami=126040.0", 1, 0.02929973630237328, 0.0019821605550049554], "isController": false}]}, function(index, item){
        switch(index){
            case 2:
            case 3:
                item = item.toFixed(2) + '%';
                break;
        }
        return item;
    }, [[1, 1]]);

        // Create top5 errors by sampler
    createTable($("#top5ErrorsBySamplerTable"), {"supportsControllersDiscrimination": false, "overall": {"data": ["Total", 50450, 3413, "500", 3410, "Non HTTP response code: java.net.BindException/Non HTTP response message: Address already in use: getsockopt", 1, "TUTARSIZLIK (G-5 atomiklik?) Senaryo B: 200 donen transfer=21846, A=9962.0, B=10026.0, A+B=19988.0 (beklenen 20000)", 1, "TUTARSIZLIK (kayip guncelleme?) Senaryo A: 200 donen yatirma=12604, beklenen bakiye=126040, gercek bakiye=28140.0, SUCCESS kayit sayisi=12604, kayit toplami=126040.0", 1, "", ""], "isController": false}, "titles": ["Sample", "#Samples", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors"], "items": [{"data": ["K2 Ortak hesap işlem geçmişi + tutarlılık", 1, 1, "TUTARSIZLIK (kayip guncelleme?) Senaryo A: 200 donen yatirma=12604, beklenen bakiye=126040, gercek bakiye=28140.0, SUCCESS kayit sayisi=12604, kayit toplami=126040.0", 1, "", "", "", "", "", "", "", ""], "isController": false}, {"data": ["K4 Hesap B bakiyesi + toplam kontrolü", 1, 1, "TUTARSIZLIK (G-5 atomiklik?) Senaryo B: 200 donen transfer=21846, A=9962.0, B=10026.0, A+B=19988.0 (beklenen 20000)", 1, "", "", "", "", "", "", "", ""], "isController": false}, {"data": [], "isController": false}, {"data": ["B2 Transfer B -> A (1 TL)", 12617, 1691, "500", 1691, "", "", "", "", "", "", "", ""], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": ["B1 Transfer A -> B (1 TL)", 12639, 1719, "500", 1719, "", "", "", "", "", "", "", ""], "isController": false}, {"data": ["A1 Para yatır (10 TL)", 12605, 1, "Non HTTP response code: java.net.BindException/Non HTTP response message: Address already in use: getsockopt", 1, "", "", "", "", "", "", "", ""], "isController": false}]}, function(index, item){
        return item;
    }, [[0, 0]], 0);

});
