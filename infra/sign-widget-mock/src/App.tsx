import React, { useCallback } from 'react';
import DimmerViewBlock from 'components/DimmerViewBlock';
import InstallBlock from 'components/InstallBlock';
import MakeTechnicalCertBlock from 'components/MakeTechnicalCertBlock';
import PkBlock from 'components/PkBlock';
import PkInfoBlock from 'components/PkInfoBlock';
import PkTypesBlock from 'components/PkTypesBlock';
import ProxySettingsBlock from 'components/ProxySettingsBlock';
import ResultBlock from 'components/ResultBlock';
import SignBlock from 'components/SignBlock';
import StatusBlock from 'components/StatusBlock';
import TitleBlock from 'components/TitleBlock';

const DEFAULT_STATE = {
  titleBlock: true,
  pkTypesBlock: true,
  dimmerViewBlock: false,
  statusBlock: false,
  installBlock: false,
  proxySettingsBlock: false,
  pkBlock: true,
  pkInfoBlock: false,
  makeTechnicalCertBlock: false,
  signBlock: false,
  resultBlock: false,
};

// const PK_INFO_PAGE_STATE = {
//   pkTypesBlock: false,
//   pkBlock: false,
//   signBlock: false,
//   pkInfoBlock: true,
//   resultBlock: false,
// };

function App() {
  const [visibilityState, setVisibilityState] = React.useState(DEFAULT_STATE);
  const handleReadKeyClick = useCallback(() => {
    // setVisibilityState({ ...DEFAULT_STATE, ...PK_INFO_PAGE_STATE });
    setVisibilityState(DEFAULT_STATE);
  }, []);
  const handleInfoBackClick = useCallback(() => {
    setVisibilityState(DEFAULT_STATE);
  }, []);
  return (
    <div id="mainBlock" className="Block">
      {visibilityState.titleBlock && <TitleBlock />}
      {visibilityState.pkTypesBlock && <PkTypesBlock />}
      {visibilityState.dimmerViewBlock && <DimmerViewBlock />}
      {visibilityState.statusBlock && <StatusBlock />}
      {visibilityState.statusBlock && <InstallBlock />}
      {visibilityState.proxySettingsBlock && <ProxySettingsBlock />}
      {visibilityState.pkBlock && <PkBlock onReadKeyClick={handleReadKeyClick} onResetKey={handleInfoBackClick} />}
      {visibilityState.pkInfoBlock && <PkInfoBlock onBackClick={handleInfoBackClick} />}
      {visibilityState.makeTechnicalCertBlock && <MakeTechnicalCertBlock />}
      {visibilityState.signBlock && <SignBlock />}
      {visibilityState.resultBlock && <ResultBlock />}
    </div>
  );
}

export default App;
