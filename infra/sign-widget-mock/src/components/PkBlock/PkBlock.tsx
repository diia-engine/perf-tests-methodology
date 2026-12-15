import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import clsx from 'clsx';
import styles from 'main.module.scss';
import cas from 'constants/CAs.json';
import PostMessagesService from 'services/PostMessages.service';

type PkBlockProps = {
  onReadKeyClick: () => void,
  onResetKey: () => void,
};

export default function PkBlock({ onReadKeyClick, onResetKey }: PkBlockProps) {
  const pkReadFileInput = useRef<HTMLInputElement>(null);
  const pkReadFileCertsInput = useRef<HTMLInputElement>(null);
  const pkReadKMCertsInput = useRef<HTMLInputElement>(null);
  const handlePkReadFileInputClick = useCallback(() => {
    // document.getElementById('pkReadFileInput').click();
    pkReadFileInput.current!.click();
  }, []);
  const handlePkReadFileCertsInputClick = useCallback(() => {
    // document.getElementById('pkReadFileCertsInput').click();
    pkReadFileCertsInput.current!.click();
  }, []);
  const handlePkReadKMCertsInputClick = useCallback(() => {
    // document.getElementById('pkReadKMCertsInput').click();
    pkReadKMCertsInput.current!.click();
  }, []);
  const [pkReadFileButtonEnabled, setPkReadFileButtonEnabled] = useState(false);
  const [pkReadKMButtonEnabled] = useState(false);
  const [pkReadSIMButtonEnabled] = useState(false);
  const [pkReadKSPButtonEnabled] = useState(false);
  const [pkWriteFileButtonEnabled] = useState(false);
  const [pkWriteKMButtonEnabled] = useState(false);
  const [pkReadFileTextFieldValue, setPkReadFileTextFieldValue] = useState('');
  const [pkReadKMPasswordTextFieldEnabled, setPkReadKMPasswordTextField] = useState(false);
  const caList = useMemo(() => ['Визначити автоматично'].concat(cas.map((ca) => ca.issuerCNs[0])), []);

  const handlePkReadFileInputChange = useCallback(({ target }) => {
    setPkReadFileTextFieldValue((target.files && target.files[0]) ? target.files[0].name : '');
  }, []);
  const handleReadKeyClick = useCallback(() => {
    onReadKeyClick();
    PostMessagesService.sendKeyData();
  }, [onReadKeyClick]);

  useEffect(() => {
    PostMessagesService.keyName = pkReadFileTextFieldValue;
    if (pkReadFileTextFieldValue) {
      setPkReadFileButtonEnabled(true);
      setPkReadKMPasswordTextField(true);
    } else {
      setPkReadFileButtonEnabled(false);
      setPkReadKMPasswordTextField(false);
    }

  }, [pkReadFileTextFieldValue]);

  useEffect(() => {
    PostMessagesService.onKeyReset(onResetKey);
  }, [onResetKey]);
  return (
    <div id="pkBlock" className="Block">
      <div id="proxyButtonBlock" className="Block" style={{ display: 'none' }}>
        <div className="ButtonBlock">
          <div id="proxyButton" className="Button">
            <a href="#" title="Налаштування">
              Налаштування
            </a>
          </div>
        </div>
      </div>
      <div id="pkCABloсk" className="Block">
        <div id="pkCASelectBlock" className="Block">
          <label id="pkCATitleLabel">Кваліфікований надавач ел. довірчих послуг:</label>
          <br />
          <select id="pkCASelect" className="Select">
            {caList.map((name, index) => (
              <option key={name} value={index}>
                {name}
              </option>
            ))}
          </select>
        </div>
      </div>

      <div id="pkReadFileBlock" className="Block VisibleBlock">
        <div id="pkReadFileSelectFileBlock" className="Block">
          <label id="pkReadFileTitleLabel">Особистий ключ (Key-6.dat, *.pfx, *.pk8, *.zs2 або *.jks):</label>
          <br />
          <div className="FlexBlock">
            <input
              id="pkReadFileTextField"
              className="TextField"
              type="text"
              readOnly
              value={pkReadFileTextFieldValue}
              onClick={handlePkReadFileInputClick}
            />
            <div id="pkReadFileSelectButton" className="Button ButtonWithLeftMargin">
              <a href="#" title="Обрати" onClick={handlePkReadFileInputClick}>
                Обрати
              </a>
              <input
                onChange={handlePkReadFileInputChange}
                ref={pkReadFileInput}
                id="pkReadFileInput"
                type="file"
                accept=".dat,.pfx,.pk8,.zs2,.jks"
              ></input>
            </div>
          </div>
        </div>
        <div id="pkReadFileSelectAliasBlock" className="Block" style={{ display: 'none' }}>
          <label>{"Ім'я ключа:"}</label>
          <br />
          <select id="pkReadFileAliasSelect" className="Select"></select>
        </div>
        <div id="pkReadFilePasswordBlock" className="Block">
          <label>Пароль захисту ключа:</label>
          <br />
          <input
            id="pkReadFilePasswordTextField"
            className="TextField"
            type="password"
            disabled={!pkReadKMPasswordTextFieldEnabled}
          />
        </div>
        <div id="pkReadFileCertsBlock" className="Block" style={{ display: 'none' }}>
          <label>Сертифікати ос. ключа (*.cer або *.crt):</label>
          <br />
          <div className="FlexBlock">
            <input
              id="pkReadFileCertsTextField"
              className="TextField"
              type="text"
              readOnly
              onClick={handlePkReadFileCertsInputClick}
            />
            <div id="pkReadFileCertsFileSelectButton" className="Button ButtonWithLeftMargin">
              <a href="#" title="Обрати" onClick={handlePkReadFileCertsInputClick}>
                Обрати
              </a>
              <input
                ref={pkReadFileCertsInput}
                id="pkReadFileCertsInput"
                type="file"
                multiple
                accept=".cer,.crt"
              ></input>
            </div>
          </div>
        </div>
        <div id="pkReadFileButtonBlock" className="ButtonBlock">
          <br />
          <div id="pkReadFileButton" className={clsx('Button', !pkReadFileButtonEnabled && styles.disabled)}>
            <a href="#" title="Зчитати" onClick={handleReadKeyClick}>
              Зчитати
            </a>
          </div>
        </div>
      </div>

      <div id="pkReadKMBlock" className="Block" style={{ display: 'none' }}>
        <div id="pkReadKMSelectBlock" className="Block">
          <label id="pkReadKMTitleLabel">Носій особистого ключа:</label>
          <br />
          <select id="pkReadKMSelect" className="Select"></select>
        </div>
        <div id="pkReadKMUserBlock" className="Block" style={{ display: 'none' }}>
          <label id="pkReadKMUserTitleLabel">{"Ім'я користувача:"}</label>
          <br />
          <input id="pkReadKMUserTextField" className="TextField" disabled />
        </div>
        <div id="pkReadKMPasswordBlock" className="Block">
          <label>Пароль захисту ключа:</label>
          <br />
          <input id="pkReadKMPasswordTextField" className="TextField" type="password" disabled />
        </div>
        <div id="pkReadKMCertsBlock" className="Block" style={{ display: 'none' }}>
          <label>Сертифікати ос. ключа (*.cer або *.crt):</label>
          <br />
          <div className="FlexBlock">
            <input
              id="pkReadKMCertsTextField"
              className="TextField"
              type="text"
              readOnly
              onClick={handlePkReadKMCertsInputClick}
            />
            <div id="pkReadKMCertsFileSelectButton" className="Button ButtonWithLeftMargin">
              <a href="#" title="Обрати" onClick={handlePkReadKMCertsInputClick}>
                Обрати
              </a>
              <input ref={pkReadKMCertsInput} id="pkReadKMCertsInput" type="file" multiple accept=".cer,.crt"></input>
            </div>
          </div>
        </div>
        <div id="pkReadKMButtonBlock" className="ButtonBlock">
          <br />
          <div id="pkReadKMButton" className={clsx('Button', !pkReadKMButtonEnabled && styles.disabled)}>
            <a href="#" title="Зчитати">
              Зчитати
            </a>
          </div>
        </div>
      </div>

      <div id="pkReadSIMBlock" className="Block" style={{ display: 'none' }}>
        <div id="pkReadSIMSelectBlock" className="Block">
          <label id="pkReadSIMTitleLabel">Мобільний оператор:</label>
          <br />
          <select id="pkReadSIMSelect" className="Select">
            <option value="1">Київстар</option>
            <option value="2">Vodafone</option>
          </select>
        </div>
        <div id="pkReadSIMKeyIdBlock" className="Block" style={{ display: 'none' }}>
          <label>Тип користувача:</label>
          <br />
          <select id="pkReadSIMKeyIdSelect" className="Select">
            <option value="1">Фізична особа</option>
            <option value="2">ФОП/Представник юридичної особи</option>
          </select>
        </div>
        <div id="pkReadSIMMSISDNBlock" className="Block">
          <label>Номер телефону:</label>
          <br />
          <div className="FlexBlock">
            <label>+380</label>
            <input id="pkReadSIMMSISDNTextField" className="TextField" type="text" maxLength={9} disabled />
          </div>
        </div>
        <div id="pkReadSIMButtonBlock" className="ButtonBlock">
          <br />
          <div id="pkReadSIMButton" className={clsx('Button', !pkReadSIMButtonEnabled && styles.disabled)}>
            <a href="#" title="Зчитати">
              Зчитати
            </a>
          </div>
        </div>
      </div>

      <div id="pkReadKSPBlock" className="Block" style={{ display: 'none' }}>
        <div id="pkReadKSPSelectBlock" className="Block">
          <label id="pkReadKSPTitleLabel">Тип сервісу підпису:</label>
          <br />
          <select id="pkReadKSPSelect" className="Select"></select>
        </div>
        <div id="pkReadKSPUserIdBlock" className="Block">
          <label>Ідентифікатор користувача:</label>
          <br />
          <input id="pkReadKSPUserIdTextField" className="TextField" type="text" disabled />
        </div>
        <div id="pkReadKSPButtonBlock" className="ButtonBlock">
          <br />
          <div id="pkReadKSPButton" className={clsx('Button', !pkReadKSPButtonEnabled && styles.disabled)}>
            <a href="#" title="Зчитати">
              Зчитати
            </a>
          </div>
        </div>
      </div>

      <div id="pkWriteFileBlock" className="Block" style={{ display: 'none' }}>
        <div id="pkWriteFileSelectFileBlock" className="Block">
          <label>Ім`я файла з особистим ключем:</label>
          <br />
          <input id="pkWriteFileTextField" className="TextField" type="text" defaultValue="Key-6.dat" />
        </div>
        <div id="pkWriteFilePasswordBlock" className="Block">
          <label>Пароль захисту ключа:</label>
          <br />
          <input id="pkWriteFilePasswordTextField" className="TextField" type="password" disabled />
        </div>
        <div id="pkWriteFilePasswordConfirmBlock" className="Block">
          <label>Підтвердження пароля захисту ключа:</label>
          <br />
          <input id="pkWriteFilePasswordConfirmTextField" className="TextField" type="password" disabled />
        </div>
        <div id="pkWriteFileButtonBlock" className="ButtonBlock">
          <br />
          <div id="pkWriteFileButton" className={clsx('Button', !pkWriteFileButtonEnabled && styles.disabled)}>
            <a href="#" title="Сформувати">
              Сформувати
            </a>
          </div>
        </div>
      </div>

      <div id="pkWriteKMBlock" className="Block" style={{ display: 'none' }}>
        <div id="pkWriteKMSelectBlock" className="Block">
          <label id="pkWriteKMTitleLabel">Носій особистого ключа:</label>
          <br />
          <select id="pkWriteKMSelect" className="Select"></select>
        </div>
        <div id="pkWriteKMUserBlock" className="Block" style={{ display: 'none' }}>
          <label id="pkWriteKMUserTitleLabel">{"Ім'я користувача:"}</label>
          <br />
          <input id="pkWriteKMUserTextField" className="TextField" disabled />
        </div>
        <div id="pkWriteKMPasswordBlock" className="Block">
          <label>Пароль захисту ключа:</label>
          <br />
          <input id="pkWriteKMPasswordTextField" className="TextField" type="password" disabled />
        </div>
        <div id="pkWriteKMPasswordConfirmBlock" className="Block">
          <label>Підтвердження пароля захисту ключа:</label>
          <br />
          <input id="pkWriteKMPasswordConfirmTextField" className="TextField" type="password" disabled />
        </div>
        <div id="pkWriteKMButtonBlock" className="ButtonBlock">
          <br />
          <div id="pkWriteKMButton" className={clsx('Button', !pkWriteKMButtonEnabled && styles.disabled)}>
            <a href="#" title="Сформувати">
              Сформувати
            </a>
          </div>
        </div>
      </div>
    </div>
  );
}
