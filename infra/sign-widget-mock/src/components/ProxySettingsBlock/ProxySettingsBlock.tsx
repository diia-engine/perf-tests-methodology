import React from 'react';

export default function ProxySettingsBlock() {
  return (
    <div id="proxySettingsBlock" className="Block">
      <div>
        <input id="proxyUseCheckbox" className="Checkbox" type="checkbox" />Підключатися через proxy-сервер
      </div>
      <div id="proxyUseBlock" className="Block">
        <label>DNS-ім`я чи ip-адреса proxy-сервера, TCP-порт:</label>
        <br />
        <div className="FlexBlock">
          <input id="proxyAddressTextField" className="TextField" type="text" />:
          <input id="proxyPortTextField" className="TextField" type="text" maxLength={5} />
        </div>
        <br />
        <br />
        <div>
          <input id="proxyAuthCheckbox" className="Checkbox" type="checkbox" />Автентифікуватися на proxy-сервері
        </div>
        <div id="proxyAuthBlock" className="Block">
          <label>{"Ім'я користувача:"}</label>
          <br />
          <input id="proxyUserTextField" className="TextField" type="text" />
          <br />
          <label>Пароль:</label>
          <br />
          <input id="proxyPasswordTextField" className="TextField" type="password" />
          <br />
        </div>
      </div>
      <div id="proxySaveBlock" className="ButtonBlock">
        <br />
        <div id="proxySaveButton" className="Button">
          <a href="#" title="Зберегти">
            Зберегти
          </a>
        </div>
        <div id="proxyCancelButton" className="Button">
          <a href="#" title="Відміна">
            Відміна
          </a>
        </div>
      </div>
    </div>
  );
}
