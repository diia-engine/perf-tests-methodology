import clsx from 'clsx';
import React, { useCallback, useState } from 'react';
import styes from 'main.module.scss';

export default function SignBlock() {
  const signInFileInput = React.useRef<HTMLInputElement>(null);
  const handleSignInFileInputClick = useCallback(() => {
    signInFileInput.current!.click();
  }, []);
  const [signButtonEnabled] = useState(false);
  return (
    <div id="signBlock" className="Block">
      <div id="signParamsBlock" className="Block">
        <div id="signTypeBlock" className="Block">
          <label>Тип підпису:</label>
          <br />
           {/* align="left" */}
          <input
            type="radio"
            name="signTypesRadio"
            id="signTypeCAdESIntRadioButtonInput"
            value="1"
            defaultChecked
          />
          <label htmlFor="signTypeCAdESIntRadioButtonInput">Дані та підпис в одному файлі (формат CAdES)</label>
          <br />
           {/* align="left" */}
          <input type="radio" name="signTypesRadio" id="signTypeCAdESExtRadioButtonInput" value="2" />
          <label htmlFor="signTypeCAdESExtRadioButtonInput">Дані та підпис окремими файлами (формат CAdES)</label>
          <br />
           {/* align="left" */}
          <input type="radio" name="signTypesRadio" id="signTypeASiCSRadioButtonInput" value="3" />
          <label htmlFor="signTypeASiCSRadioButtonInput">Дані та підпис в архіві (формат ASiC-S)</label>
          <br />
        </div>
        <div id="signAlgoBlock" className="Block">
          <label>Алгоритм підпису:</label>
          <br />
          <select id="signAlgoSelect" className="Select"></select>
        </div>
        <div id="signFormatBlock" className="Block">
          <label>Формат підпису:</label>
          <br />
          <select id="signFormatSelect" className="Select">
            <option value="16">з повними даними для перевірки (CAdES-X-Long)</option>
            <option value="8">з посиланням на повні дані для перевірки (CAdES-C)</option>
            <option value="4">з позначкою часу від КЕП (CAdES-T)</option>
            <option value="1">базовий (CAdES-BES)</option>
          </select>
        </div>
        <div id="signInFileSelectBlock" className="Block">
          <label>Файл для підпису:</label>
          <br />
          <div className="FlexBlock">
            <input
              id="signInFileTextField"
              className="TextField"
              type="text"
              readOnly
              onClick={handleSignInFileInputClick}
            />
            <div id="signInFileSelectButton" className="Button ButtonWithLeftMargin">
              <a
                href="#"
                title="Обрати"
                onClick={handleSignInFileInputClick}
              >
                Обрати
              </a>
              <input ref={signInFileInput} id="signInFileInput" type="file"></input>
            </div>
          </div>
        </div>
        <div id="signOutFileSelectBlock" className="Block" style={{ display: 'none' }}>
          <label>Ім`я файла з підписом:</label>
          <br />
          <input id="signOutFileTextField" className="TextField" type="text" readOnly value="" />
        </div>
        <div id="signButtonBlock" className="ButtonBlock">
          <br />
          <div id="signButton" className={clsx('Button', !signButtonEnabled && styes.disabled)}>
            <a href="#" title="Підписати">
              Підписати
            </a>
          </div>
          <div id="signCancelButton" className="Button">
            <a href="#" title="Відміна">
              Відміна
            </a>
          </div>
        </div>
      </div>
    </div>
  );
}
