import React, { useCallback, useRef } from 'react';

export default function MakeTechnicalCertBlock() {
  const euFileInputRef = useRef<HTMLInputElement>(null);
  const euKepFileInputRef = useRef<HTMLInputElement>(null);
  const handleEuUploadClick = useCallback(() => {
    // "document.getElementById('makeTechnicalCertEUFileInput').click();"
    euFileInputRef.current!.click();
  }, []);
  const handleEuKepUploadClick = useCallback(() => {
    // document.getElementById('makeTechnicalCertEUKEPFileInput').click();
    euKepFileInputRef.current!.click();
  }, []);
  return (
    <div id="makeTechnicalCertBlock" className="Block">
      <div id="makeTechnicalCertDeviceNameBlock" className="Block">
        <label id="makeTechnicalCertDeviceNameTitleLabel">Назва технічного пристрою:</label>
        <br />
        <input id="makeTechnicalCertDeviceNameTextField" className="TextField" type="text" maxLength={64} />
      </div>
      <div id="makeTechnicalCertEUFileBlock" className="Block">
        <label>Файл із запитом (ЕЦП, EU.p10):</label>
        <br />
        <div className="FlexBlock">
          <input
            id="makeTechnicalCertEUFileTextField"
            className="TextField"
            type="text"
            readOnly={true}
            onClick={handleEuUploadClick}
          />
          <div id="makeTechnicalCertEUFileSelectButton" className="Button ButtonWithLeftMargin">
            <a href="#" title="Обрати" onClick={handleEuUploadClick}>
              Обрати
            </a>
            <input ref={euFileInputRef} id="makeTechnicalCertEUFileInput" type="file" accept=".p10"></input>
          </div>
        </div>
      </div>
      <div id="makeTechnicalCertEUKEPFileBlock" className="Block">
        <label>Файл із запитом (протокол розподілу ключів, EU-KEP.p10):</label>
        <br />
        <div className="FlexBlock">
          <input
            id="makeTechnicalCertEUKEPFileTextField"
            className="TextField"
            type="text"
            readOnly
            onClick={handleEuKepUploadClick}
          />
          <div id="makeTechnicalCertEUKEPFileSelectButton" className="Button ButtonWithLeftMargin">
            <a href="#" title="Обрати" onClick={handleEuKepUploadClick}>
              Обрати
            </a>
            <input ref={euKepFileInputRef} id="makeTechnicalCertEUKEPFileInput" type="file" accept=".p10"></input>
          </div>
        </div>
      </div>
      <div id="makeTechnicalCertButtonsBlock" className="ButtonBlock">
        <br />
        <div id="makeTechnicalCertNextButton" className="Button">
          <a href="#" title="Далі">
            Сформувати
          </a>
        </div>
      </div>
    </div>
  );
}
