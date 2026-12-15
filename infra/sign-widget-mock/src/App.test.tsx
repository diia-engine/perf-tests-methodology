import React from 'react';
import ReactDOM from 'react-dom';
import App from './App';
import { shallow } from 'enzyme';
import PkBlock from 'components/PkBlock';

describe('App', () => {
  it('renders without crashing', () => {
    const div = document.createElement('div');
    ReactDOM.render(<App />, div);
    ReactDOM.unmountComponentAtNode(div);
  });
  it('should set correct visibility state when handleReadKeyClick called', () => {
    // const newState = {
    //   dimmerViewBlock: false,
    //   installBlock: false,
    //   makeTechnicalCertBlock: false,
    //   pkBlock: false,
    //   pkInfoBlock: true,
    //   pkTypesBlock: false,
    //   proxySettingsBlock: false,
    //   resultBlock: false,
    //   signBlock: false,
    //   statusBlock: false,
    //   titleBlock: true,
    // };
    const newState = {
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
    const setStateMock = jest.fn();
    const useStateMock: any = (state: any) => [state, setStateMock];
    jest.spyOn(React, 'useState').mockImplementation(useStateMock);
    const wrapper = shallow(<App />);
    const component = wrapper.find(PkBlock);
    component.props().onReadKeyClick();
    expect(setStateMock).toHaveBeenCalledWith(newState);
  });
  it('should set correct visibility state when handleInfoBackClick called', () => {
    const newState = {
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
    const setStateMock = jest.fn();
    const useStateMock: any = (state: any) => [state, setStateMock];
    jest.spyOn(React, 'useState').mockImplementation(useStateMock);
    const wrapper = shallow(<App />);
    const component = wrapper.find(PkBlock);
    component.props().onResetKey();
    expect(setStateMock).toHaveBeenCalledWith(newState);
  });
});


