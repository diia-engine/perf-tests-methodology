import React from 'react';
import { shallow } from 'enzyme';

import ResultBlock from '../ResultBlock';


describe('ResultBlock', () => {
  it('should render div with correct id', () => {
    const wrapper = shallow(<ResultBlock />);
    expect(wrapper.find('#resultBlock').exists()).toBeTruthy();
  });
});
