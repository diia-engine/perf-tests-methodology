import React from 'react';

export default function PkTypesBlock() {
  return (
    <div id="pkTypesBlock" className="Block">
      <label>Тип носія особистого ключа:</label>
      <br />
      <div id="pkTypeFileRadioButton">
        {/* align="left" */}
        <input type="radio" name="pkTypesRadio" id="pkTypeFileRadioButtonInput" value="1" defaultChecked={true} />
        <label id="pkTypeFileTitle" htmlFor="pkTypeFileRadioButtonInput">
          Файловий носій (flash-диск, CD-диск, SD-картка тощо)
        </label>
        <br />
      </div>
      <div id="pkTypeKMRadioButton">
         {/* align="left" */}
        <input type="radio" name="pkTypesRadio" id="pkTypeKMRadioButtonInput" value="2" />
        <label id="pkTypeKMTitle" htmlFor="pkTypeKMRadioButtonInput">
          Захищений носій (е.ключ Алмаз-1К, Кристал-1, Гряда-301, ID-картка тощо)
        </label>
        <br />
      </div>
      <div id="pkTypeSIMRadioButton">
         {/* align="left" */}
        <input type="radio" name="pkTypesRadio" id="pkTypeSIMRadioButtonInput" value="3" />
        <label id="pkTypeSIMTitle" htmlFor="pkTypeSIMRadioButtonInput">
          SIM-картка
        </label>
        <br />
      </div>
      <div id="pkTypeKSPRadioButton" style={{ display: 'none' }}>
         {/* align="left" */}
        <input type="radio" name="pkTypesRadio" id="pkTypeKSPRadioButtonInput" value="4" />
        <label id="pkTypeKSPTitle" htmlFor="pkTypeKSPRadioButtonInput">
          Носій у складі сервісу
        </label>
        <br />
      </div>
    </div>
  );
}
