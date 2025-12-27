<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Проверка BIN/IIN номера карты</title>
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <script src="https://cdnjs.cloudflare.com/ajax/libs/jquery.mask/1.14.16/jquery.mask.min.js"></script>
    <style>
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            max-width: 1000px;
            margin: 0 auto;
            padding: 20px;
            background: #f8f9fa;
            line-height: 1.6;
        }
        .container {
            background: white;
            border-radius: 10px;
            padding: 30px;
            box-shadow: 0 0 20px rgba(0,0,0,0.1);
        }
        h1 {
            color: #2c3e50;
            text-align: center;
            margin-bottom: 30px;
            border-bottom: 3px solid #3498db;
            padding-bottom: 15px;
        }
        h2 { color: #34495e; margin-top: 30px; }
        h3 { color: #2c3e50; }

        .input-section {
            background: #e8f4fc;
            padding: 25px;
            border-radius: 8px;
            margin-bottom: 30px;
            border-left: 5px solid #3498db;
        }
        .bin-input {
            padding: 12px 15px;
            font-size: 18px;
            width: 220px;
            border: 2px solid #ddd;
            border-radius: 6px;
            font-family: monospace;
            letter-spacing: 2px;
        }
        .bin-input:focus {
            border-color: #3498db;
            outline: none;
            box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.2);
        }
        .result-card {
            border: 2px solid #27ae60;
            padding: 25px;
            margin: 25px 0;
            border-radius: 8px;
            background: #f0fff4;
            display: none;
            box-shadow: 0 4px 6px rgba(0,0,0,0.1);
        }
        .error {
            color: #e74c3c;
            margin: 15px 0;
            padding: 12px;
            background: #ffeaea;
            border-radius: 6px;
            border: 1px solid #f5c6cb;
            display: none;
            font-weight: 500;
        }
        .loader {
            display: none;
            border: 4px solid #f3f3f3;
            border-top: 4px solid #3498db;
            border-radius: 50%;
            width: 30px;
            height: 30px;
            animation: spin 1s linear infinite;
            margin: 15px auto;
        }
        @keyframes spin {
            0% { transform: rotate(0deg); }
            100% { transform: rotate(360deg); }
        }
        .example-btn {
            margin: 8px;
            padding: 10px 18px;
            background: #2c3e50;
            color: white;
            border: none;
            border-radius: 6px;
            cursor: pointer;
            font-size: 14px;
            transition: all 0.3s;
            font-weight: 500;
        }
        .example-btn:hover {
            background: #3498db;
            transform: translateY(-2px);
            box-shadow: 0 4px 8px rgba(0,0,0,0.2);
        }
        .history-item {
            padding: 12px 15px;
            border-bottom: 1px solid #eee;
            margin: 8px 0;
            background: #f8f9fa;
            border-radius: 6px;
            transition: background 0.3s;
        }
        .history-item:hover {
            background: #e9ecef;
        }
        .result-item {
            margin: 12px 0;
            padding: 8px 0;
            border-bottom: 1px dashed #eee;
        }
        .result-label {
            font-weight: bold;
            color: #2c3e50;
            display: inline-block;
            width: 200px;
            min-width: 200px;
        }
        .result-value {
            color: #34495e;
        }
        .flag {
            font-size: 24px;
            margin-right: 10px;
            vertical-align: middle;
        }
        .stats-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
            gap: 20px;
            margin-top: 20px;
        }
        .stats-box {
            background: #f8f9fa;
            padding: 20px;
            border-radius: 8px;
            border: 1px solid #dee2e6;
        }
        .card-type {
            display: inline-block;
            padding: 4px 12px;
            border-radius: 20px;
            font-size: 12px;
            font-weight: bold;
            text-transform: uppercase;
            margin-left: 10px;
        }
        .card-type-debit { background: #27ae60; color: white; }
        .card-type-credit { background: #e74c3c; color: white; }
        .card-type-prepaid { background: #f39c12; color: white; }
        .card-level {
            display: inline-block;
            padding: 4px 12px;
            border-radius: 20px;
            font-size: 12px;
            font-weight: bold;
            text-transform: uppercase;
            margin-left: 10px;
        }
        .card-level-gold { background: #f1c40f; color: #2c3e50; }
        .card-level-platinum { background: #95a5a6; color: white; }
        .card-level-premium { background: #9b59b6; color: white; }
        .card-level-classic { background: #7f8c8d; color: white; }
        .payment-system {
            font-weight: bold;
            color: #2980b9;
        }
        .info-message {
            background: #d1ecf1;
            color: #0c5460;
            padding: 12px;
            border-radius: 6px;
            margin: 15px 0;
            border: 1px solid #bee5eb;
        }
        .examples-grid {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
            gap: 10px;
            margin-top: 15px;
        }
    </style>
</head>
<body>
<div class="container">
    <h1>Проверка BIN/IIN номера карты</h1>

    <div class="input-section">
        <h3>Введите первые 6-8 цифр номера карты:</h3>
        <input type="text" id="binInput" class="bin-input" placeholder="XXXX XXXX" maxlength="9">
        <div class="loader" id="loader"></div>
        <div class="error" id="error"></div>

        <div class="info-message">
            <strong>Информация:</strong> Проверка начнется автоматически через 2 секунды после ввода цифр.
        </div>

        <h3>Примеры для тестирования:</h3>
        <div class="examples-grid">
            <button class="example-btn" data-bin="45717360">🇩🇰 Visa Denmark</button>
            <button class="example-btn" data-bin="516945">🇺🇸 MasterCard USA</button>
            <button class="example-btn" data-bin="424242">🇺🇸 Visa USA</button>
            <button class="example-btn" data-bin="220220">🇷🇺 МИР Russia</button>
            <button class="example-btn" data-bin="553420">🇰🇿 MasterCard Kazakhstan</button>
            <button class="example-btn" data-bin="677177">🇺🇸 Discover USA</button>
        </div>
    </div>

    <div class="result-card" id="resultCard">
        <h2 style="color: #27ae60; border-bottom: 2px solid #27ae60; padding-bottom: 10px;">
            Результат проверки
        </h2>
        <div id="resultContent"></div>
    </div>

    <div>
        <h2>Статистика проверок</h2>
        <div class="stats-grid">
            <div class="stats-box">
                <h3>Общая информация</h3>
                <p><strong>Всего проверок:</strong> ${stats.totalChecks!0}</p>

                <h3>Соотношение типов карт</h3>
                <#if (stats.cardTypeRatios!?size > 0)>
                    <#list stats.cardTypeRatios!?keys as type>
                        <div>
                            <#if type == "debit">
                                <span class="card-type card-type-debit">Debit</span>
                            <#elseif type == "credit">
                                <span class="card-type card-type-credit">Credit</span>
                            <#elseif type == "prepaid">
                                <span class="card-type card-type-prepaid">Prepaid</span>
                            <#else>
                                <span class="card-type">${type}</span>
                            </#if>
                            : ${stats.cardTypeRatios[type]!0}%
                        </div>
                    </#list>
                <#else>
                    <p>Нет данных</p>
                </#if>
            </div>

            <div class="stats-box">
                <h3>Топ-10 банков</h3>
                <#if (stats.topBanks!?size > 0)>
                    <#list stats.topBanks! as bank>
                        <div class="history-item">
                            ${bank.name!} <strong>(${bank.count!0})</strong>
                        </div>
                    </#list>
                <#else>
                    <p>Нет данных о банках</p>
                </#if>
            </div>

            <div class="stats-box">
                <h3>Топ-5 стран</h3>
                <#if (stats.topCountries!?size > 0)>
                    <#list stats.topCountries! as country>
                        <div class="history-item">
                            ${country.name!} <strong>(${country.count!0})</strong>
                        </div>
                    </#list>
                <#else>
                    <p>Нет данных о странах</p>
                </#if>
            </div>
        </div>
    </div>

    <div style="margin-top: 40px;">
        <h2>История проверок (последние 10)</h2>
        <div id="historyContent">
            <#if (history!?size == 0)>
                <div class="info-message">
                    История проверок пуста. Введите BIN номер для начала работы.
                </div>
            <#else>
                <#list history! as item>
                    <div class="history-item">
                        <strong>${item.bin!}</strong> -
                        ${item.bankName!}
                        <#if item.flag?? && item.flag != "">
                            <span class="flag">${item.flag}</span>
                        </#if>
                        ${item.country!}
                        <br>
                        <small>
                            Тип:
                            <#if item.cardType == "debit">
                                <span class="card-type card-type-debit">Debit</span>
                            <#elseif item.cardType == "credit">
                                <span class="card-type card-type-credit">Credit</span>
                            <#elseif item.cardType == "prepaid">
                                <span class="card-type card-type-prepaid">Prepaid</span>
                            <#else>
                                ${item.cardType!}
                            </#if>
                            |
                            Система: <span class="payment-system">${item.paymentSystem!}</span>
                            |
                            Уровень:
                            <#if item.cardLevel?lower_case?contains("gold")>
                                <span class="card-level card-level-gold">Gold</span>
                            <#elseif item.cardLevel?lower_case?contains("platinum")>
                                <span class="card-level card-level-platinum">Platinum</span>
                            <#elseif item.cardLevel?lower_case?contains("premium")>
                                <span class="card-level card-level-premium">Premium</span>
                            <#else>
                                <span class="card-level card-level-classic">Classic</span>
                            </#if>
                        </small>
                    </div>
                </#list>
            </#if>
        </div>
    </div>
</div>

<script>
    $(document).ready(function() {
        $('#binInput').mask('0000 0000');

        let checkTimeout;
        let lastValue = '';

        $('#binInput').on('input', function() {
            let value = $(this).val().replace(/\s/g, '');

            clearTimeout(checkTimeout);

            $('#error').hide();

            if (value.length > 0) {
                if (!/^\d+$/.test(value)) {
                    showError('Только цифры разрешены');
                    $('#resultCard').hide();
                    return;
                }

                if (value.length < 6) {
                    $('#resultCard').hide();
                    return;
                }

                if (value.length > 8) {
                    showError('Максимум 8 цифр');
                    $('#resultCard').hide();
                    return;
                }
            }

            if (value !== lastValue && value.length >= 6 && value.length <= 8) {
                checkTimeout = setTimeout(function() {
                    if (value === $('#binInput').val().replace(/\s/g, '')) {
                        checkBin(value);
                    }
                }, 2000);
            }

            lastValue = value;
        });

        $('.example-btn').click(function() {
            let bin = $(this).data('bin');
            $('#binInput').val(bin);
            checkBin(bin);
        });

        function checkBin(bin) {
            $('#error').hide();
            $('#loader').show();
            $('#resultCard').hide();

            $.ajax({
                url: 'check',
                method: 'POST',
                data: { bin: bin },
                dataType: 'json',
                success: function(response) {
                    $('#loader').hide();
                    if (response.success) {
                        displayResult(response.data);
                    } else {
                        showError(response.error);
                    }
                },
                error: function(xhr, status, error) {
                    $('#loader').hide();
                    showError('Ошибка сервера. Попробуйте использовать примеры для тестирования.');
                }
            });
        }

        function displayResult(data) {
            let html = '';

            html += '<div class="result-item">';
            html += '<span class="result-label">BIN номер:</span>';
            html += '<span class="result-value">' + data.bin + '</span>';
            html += '</div>';

            html += '<div class="result-item">';
            html += '<span class="result-label">Банк-эмитент:</span>';
            html += '<span class="result-value">' + (data.bankName || 'Неизвестно') + '</span>';
            html += '</div>';

            html += '<div class="result-item">';
            html += '<span class="result-label">Страна:</span>';
            html += '<span class="result-value">';
            if (data.flag) {
                html += '<span class="flag">' + data.flag + '</span> ';
            }
            html += (data.country || 'Неизвестно') + '</span>';
            html += '</div>';

            html += '<div class="result-item">';
            html += '<span class="result-label">Тип карты:</span>';
            html += '<span class="result-value">';
            if (data.cardType === 'debit') {
                html += '<span class="card-type card-type-debit">Debit</span>';
            } else if (data.cardType === 'credit') {
                html += '<span class="card-type card-type-credit">Credit</span>';
            } else if (data.cardType === 'prepaid') {
                html += '<span class="card-type card-type-prepaid">Prepaid</span>';
            } else {
                html += (data.cardType || 'Неизвестно');
            }
            html += '</span>';
            html += '</div>';

            html += '<div class="result-item">';
            html += '<span class="result-label">Платежная система:</span>';
            html += '<span class="result-value payment-system">' + (data.paymentSystem || 'Неизвестно') + '</span>';
            html += '</div>';

            html += '<div class="result-item">';
            html += '<span class="result-label">Уровень карты:</span>';
            html += '<span class="result-value">';
            if (data.cardLevel) {
                let level = data.cardLevel.toLowerCase();
                if (level.includes('gold')) {
                    html += '<span class="card-level card-level-gold">Gold</span>';
                } else if (level.includes('platinum')) {
                    html += '<span class="card-level card-level-platinum">Platinum</span>';
                } else if (level.includes('premium')) {
                    html += '<span class="card-level card-level-premium">Premium</span>';
                } else {
                    html += '<span class="card-level card-level-classic">' + data.cardLevel + '</span>';
                }
            } else {
                html += '<span class="card-level card-level-classic">Classic</span>';
            }
            html += '</span>';
            html += '</div>';

            if (data.bankPhone && data.bankPhone.trim() !== '') {
                html += '<div class="result-item">';
                html += '<span class="result-label">Телефон банка:</span>';
                html += '<span class="result-value"><a href="tel:' + data.bankPhone + '">' + data.bankPhone + '</a></span>';
                html += '</div>';
            }

            html += '<div class="result-item">';
            html += '<span class="result-label">Время проверки:</span>';
            html += '<span class="result-value">' + new Date().toLocaleString('ru-RU') + '</span>';
            html += '</div>';

            $('#resultContent').html(html);
            $('#resultCard').show();

            $('html, body').animate({
                scrollTop: $('#resultCard').offset().top - 50
            }, 500);

            setTimeout(function() {
                location.reload();
            }, 3000);
        }

        function showError(message) {
            $('#error').html(message).show();

            $('html, body').animate({
                scrollTop: $('#error').offset().top - 50
            }, 500);
        }

        $('#binInput').focus();
    });
</script>
</body>
</html>