import React from 'react';
import { shallow } from 'enzyme';

import ProxySettingsBlock from '../ProxySettingsBlock';


describe('ProxySettingsBlock', () => {
  it('should render div with correct id', () => {
    const wrapper = shallow(<ProxySettingsBlock />);
    expect(wrapper.find('#proxySettingsBlock').exists()).toBeTruthy();
  });
});
