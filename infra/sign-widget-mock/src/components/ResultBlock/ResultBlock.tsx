import React from 'react';

export default function ResultBlock() {
  return (
    <div id="resultBlock" className="Block">
      <div id="resultContentBlock">
      </div>
      <div id="resultButtonsBlock" className="ButtonBlock" style={{ display: 'none' }}>
        <br />
        <div id="resultLeftButton" className="Button">
          <a href="#" title="ОК">
            ОК
          </a>
        </div>
        <div id="resultRightButton" className="Button">
          <a href="#" title="Назад">
            Назад
          </a>
        </div>
      </div>
    </div>
  );
}
