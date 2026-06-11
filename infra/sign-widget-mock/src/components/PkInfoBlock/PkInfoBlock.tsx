import React from 'react';

type PkInfoBlockProps = {
  onBackClick: () => void,
};

export default function PkInfoBlock({ onBackClick }: PkInfoBlockProps) {
  return (
    <div id="pkInfoBlock" className="Block">
      <div className="Block InfoBlock">
        <h5 id="pkInfoSubjCN"></h5>
        <div className="Block">
          <h6>Організація</h6>
          <label id="pkInfoSubjOrg"></label>
        </div>
        <div className="Block">
          <h6>Підрозділ</h6>
          <label id="pkInfoSubjOrgUnit"></label>
        </div>
        <div className="Block">
          <h6>Посада</h6>
          <label id="pkInfoSubjTitle"></label>
        </div>
        <div id="pkInfoSubjCodesBlock" className="FlexBlock">
          <div className="FlexBlockItem">
            <h6>РНОКПП</h6>
            <label id="pkInfoSubjDRFOCode"></label>
          </div>
          <div className="FlexBlockItem">
            <h6>УНЗР</h6>
            <label id="pkInfoSubjUNZR"></label>
          </div>
          <div className="FlexBlockItem">
            <h6>ЄДРПОУ</h6>
            <label id="pkInfoSubjEDRPOUCode"></label>
          </div>
        </div>
        <div className="Block">
          <h6>Сертифікати:</h6>
          <div id="pkInfoContentBlock" className="Block">
          </div>
        </div>
      </div>
      <div id="pkInfoButtonsBlock" className="ButtonBlock">
        <br />
        <div id="pkInfoNextButton" className="Button">
          <a href="#" title="Далі">
            Далі
          </a>
        </div>
        <div id="pkInfoBackButton" className="Button">
          <a href="#" title="Назад" onClick={onBackClick}>
            Назад
          </a>
        </div>
      </div>
    </div>
  );
}
