import React from 'react';

export default function TitleBlock() {
  return (
    <div id="titleBlock" className="Block">
      <div id="titleLabelBlock" className="Block">
        <h1 id="titleLabel">Зчитування особистого ключа</h1>
      </div>
      <div id="subTitleLabelBlock" className="Block">
        <h2 id="subTitleLabel">{'Оберіть тип особистого ключа, особистий ключ та натисніть "Зчитати"'}</h2>
      </div>
      <div className="SplitLine"></div>
    </div>
  );
}
