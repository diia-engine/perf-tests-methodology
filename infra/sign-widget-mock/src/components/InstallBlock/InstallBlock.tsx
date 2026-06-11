import React, { useCallback } from 'react';

export default function InstallBlock() {
  const handleUpdateClick = useCallback(() => {
    window.location.reload();
  }, []);
  return (
    <div id="installBlock" className="Block">
      <div>
        <label id="installLabel"></label>
      </div>
      <div>
        <a id="installURL" target="_blank"></a>
      </div>
      <div>
        <a id="installHelpURL" target="_blank"></a>
      </div>
      <div className="ButtonBlock">
        <div id="updatePageButton" className="Button">
          <a href="#" title="Оновити сторінку" onClick={handleUpdateClick}>
            Оновити сторінку
          </a>
        </div>
      </div>
    </div>
  );
}
