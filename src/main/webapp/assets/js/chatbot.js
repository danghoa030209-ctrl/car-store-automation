(function () {
  'use strict';

  var current = document.currentScript;
  var scriptPath = current ? document.createElement('a') : null;
  if (scriptPath) {
    scriptPath.href = current.src;
    scriptPath = scriptPath.pathname;
  } else {
    scriptPath = window.location.pathname;
  }
  var contextPath = scriptPath.indexOf('/assets/') >= 0
    ? scriptPath.split('/assets/')[0]
    : '';

  // Thay số này bằng hotline/Zalo thật của showroom.
  var showroomPhone = '0941191311';

  var stylesheet = document.createElement('link');
  stylesheet.rel = 'stylesheet';
  stylesheet.href = contextPath + '/assets/css/chatbot.css?v=6';
  document.getElementsByTagName('head')[0].appendChild(stylesheet);

  var root = document.createElement('div');
  root.className = 'pit-chat';
  root.innerHTML =
    '<button class="pit-chat__launcher" type="button" aria-label="Mở trợ lý tư vấn xe" aria-expanded="false">' +
      '<span class="pit-chat__pulse"></span><b>AI</b>' +
      '<span class="pit-chat__launcher-copy"><strong>Hỏi Pit Crew</strong><small>Gemini tư vấn xe</small></span>' +
    '</button>' +
    '<div class="pit-chat__contacts" aria-label="Liên hệ showroom">' +
      '<a class="pit-chat__contact pit-chat__contact--zalo" href="https://zalo.me/' + showroomPhone + '" target="_blank" rel="noopener noreferrer" aria-label="Liên hệ showroom qua Zalo">' +
        '<b>Z</b><span><small>Chat Zalo</small><strong>Tư vấn nhanh</strong></span>' +
      '</a>' +
      '<a class="pit-chat__contact pit-chat__contact--phone" href="tel:' + showroomPhone + '" aria-label="Gọi showroom theo số ' + showroomPhone + '">' +
        '<b>☎</b><span><small>Hotline</small><strong>' + showroomPhone + '</strong></span>' +
      '</a>' +
    '</div>' +
    '<section class="pit-chat__panel" role="dialog" aria-label="Pit Crew AI" aria-hidden="true">' +
      '<header>' +
        '<div class="pit-chat__avatar">AI</div>' +
        '<div><strong>PIT CREW · GEMINI</strong><small class="pit-chat__status"><i></i> Sẵn sàng · dữ liệu kho trực tiếp</small></div>' +
        '<button class="pit-chat__close" type="button" aria-label="Đóng chatbot">×</button>' +
      '</header>' +
      '<div class="pit-chat__track"><span>START</span><i></i><span>CONSULT</span><i></i><span>DRIVE</span></div>' +
      '<div class="pit-chat__messages" aria-live="polite">' +
        '<div class="pit-chat__message bot">Chào bạn! Mình có thể tìm xe theo <b>ngân sách, hãng, tình trạng</b> hoặc tư vấn trả góp.</div>' +
        '<div class="pit-chat__quick">' +
          '<button type="button">Xe dưới 800 triệu</button>' +
          '<button type="button">Tính trả góp 30% trong 36 tháng</button>' +
          '<button type="button">So sánh Toyota và Ford</button>' +
          '<button type="button">Xe LIMITED</button>' +
        '</div>' +
      '</div>' +
      '<form class="pit-chat__form">' +
        '<input name="message" maxlength="300" autocomplete="off" placeholder="Ví dụ: Toyota dưới 1 tỷ..." aria-label="Câu hỏi cho chatbot">' +
        '<button type="submit" aria-label="Gửi câu hỏi">➤</button>' +
      '</form>' +
      '<p class="pit-chat__note">Gợi ý dựa trên xe đang có tại showroom.</p>' +
    '</section>';
  document.body.appendChild(root);

  var launcher = root.querySelector('.pit-chat__launcher');
  var panel = root.querySelector('.pit-chat__panel');
  var close = root.querySelector('.pit-chat__close');
  var form = root.querySelector('.pit-chat__form');
  var input = form.elements.message;
  var messages = root.querySelector('.pit-chat__messages');
  var status = root.querySelector('.pit-chat__status');
  var note = root.querySelector('.pit-chat__note');

  function hasClass(element, name) {
    return (' ' + element.className + ' ').indexOf(' ' + name + ' ') >= 0;
  }

  function toggle(open) {
    if (open && !hasClass(root, 'is-open')) {
      root.className += ' is-open';
    } else if (!open) {
      root.className = root.className.replace(/\s*is-open/g, '');
    }
    launcher.setAttribute('aria-expanded', String(open));
    panel.setAttribute('aria-hidden', String(!open));
    if (open) {
      window.setTimeout(function () { input.focus(); }, 180);
    }
  }

  function addMessage(content, type) {
    var element = document.createElement('div');
    element.className = 'pit-chat__message ' + type;
    if (typeof content === 'string') {
      element.textContent = content;
    } else {
      element.appendChild(content);
    }
    messages.appendChild(element);
    messages.scrollTop = messages.scrollHeight;
    return element;
  }

  function escapeHtml(value) {
    var element = document.createElement('span');
    element.textContent = value || '';
    return element.innerHTML;
  }

  function carResults(cars) {
    if (!cars || !cars.length) {
      return;
    }
    var list = document.createElement('div');
    list.className = 'pit-chat__cars';
    for (var index = 0; index < cars.length; index += 1) {
      var car = cars[index];
      var link = document.createElement('a');
      link.href = contextPath + '/car?id=' + encodeURIComponent(car.id);
      link.innerHTML =
        '<span><b></b>' + escapeHtml(car.meta) + '</span>' +
        '<strong>' + escapeHtml(car.name) + '</strong>' +
        '<small>' + escapeHtml(car.price) + ' · Xem xe →</small>';
      list.appendChild(link);
    }
    addMessage(list, 'bot cars');
  }

  function sourceResults(sources) {
    if (!sources || !sources.length) {
      return;
    }
    var list = document.createElement('div');
    list.className = 'pit-chat__sources';
    var heading = document.createElement('strong');
    heading.textContent = 'Nguồn trên Internet';
    list.appendChild(heading);
    for (var index = 0; index < sources.length; index += 1) {
      var source = sources[index];
      if (!/^https?:\/\//i.test(source.url || '')) {
        continue;
      }
      var link = document.createElement('a');
      link.href = source.url;
      link.target = '_blank';
      link.rel = 'noopener noreferrer';
      link.textContent = source.title || 'Nguồn tham khảo';
      list.appendChild(link);
    }
    addMessage(list, 'bot sources');
  }

  function finishRequest() {
    input.disabled = false;
    input.focus();
  }

  function ask(text) {
    var value = text.replace(/^\s+|\s+$/g, '');
    if (!value) {
      return;
    }
    addMessage(value, 'user');
    input.value = '';
    input.disabled = true;
    var loading = addMessage('Pit Crew đang kiểm tra kho xe...', 'bot loading');
    var request = new XMLHttpRequest();
    request.open('POST', contextPath + '/chat', true);
    request.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded;charset=UTF-8');
    request.onreadystatechange = function () {
      if (request.readyState !== 4) {
        return;
      }
      if (request.status >= 200 && request.status < 300) {
        try {
          var data = JSON.parse(request.responseText);
          loading.parentNode.removeChild(loading);
          var modeLabels = {
            'gemini': 'Gemini AI · dữ liệu kho SQL trực tiếp',
            'gemini-web': 'Gemini + Google Search · có nguồn tham khảo',
            'inventory': 'Bộ lọc kho trực tiếp · dữ liệu SQL Server',
            'gemini-no-key': 'Chưa cấu hình Gemini API key · chế độ nội bộ',
            'gemini-auth-error': 'Gemini API key không hợp lệ · chế độ nội bộ',
            'gemini-quota-error': 'Gemini đã hết hạn mức · chế độ nội bộ',
            'gemini-model-error': 'Không tìm thấy model Gemini · chế độ nội bộ',
            'gemini-connection-error': 'Không kết nối được Gemini · chế độ nội bộ'
          };
          var modeText = modeLabels[data.mode] || 'Chế độ nội bộ · dữ liệu kho trực tiếp';
          status.innerHTML = '<i></i> ' + modeText;
          note.textContent = modeText;
          addMessage(data.reply, 'bot');
          sourceResults(data.sources);
          carResults(data.cars);
        } catch (error) {
          loading.textContent = 'Pit Crew nhận được dữ liệu không hợp lệ. Bạn thử lại nhé.';
          loading.className = 'pit-chat__message bot';
        }
      } else {
        loading.textContent = 'Pit Crew đang tạm mất kết nối. Bạn thử lại sau nhé.';
        loading.className = 'pit-chat__message bot';
      }
      finishRequest();
    };
    request.onerror = function () {
      loading.textContent = 'Pit Crew đang tạm mất kết nối. Bạn thử lại sau nhé.';
      loading.className = 'pit-chat__message bot';
      finishRequest();
    };
    request.send('message=' + encodeURIComponent(value));
  }

  launcher.onclick = function () {
    toggle(!hasClass(root, 'is-open'));
  };
  close.onclick = function () {
    toggle(false);
  };
  form.onsubmit = function (event) {
    event.preventDefault();
    ask(input.value);
  };

  var quickButtons = root.querySelectorAll('.pit-chat__quick button');
  for (var index = 0; index < quickButtons.length; index += 1) {
    quickButtons[index].onclick = function () {
      ask(this.textContent);
    };
  }
  document.addEventListener('keydown', function (event) {
    if (event.keyCode === 27 && hasClass(root, 'is-open')) {
      toggle(false);
    }
  });
}());
