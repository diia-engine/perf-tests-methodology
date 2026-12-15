import React from 'react';

export default function DimmerViewBlock() {
  return (
    <div id="dimmerViewBlock">
      <div
        style={{
          display: 'table',
          position: 'absolute',
          top: '0px',
          left: '0px',
          height: '100%',
          width: '100%',
        }}>
        <div style={{ display: 'table-cell', verticalAlign: 'middle' }}>
          <label id="dimmerViewMessageLabel" style={{ lineHeight: 'normal' }}></label>
          <div id="dimmerViewQRCodeBlock" className="Block" style={{ display: 'none' }}>
          </div>
        </div>
      </div>
    </div>
  );
}
