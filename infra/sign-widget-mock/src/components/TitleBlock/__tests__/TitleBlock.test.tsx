import React from 'react';
import { shallow } from 'enzyme';

import TitleBlock from '../TitleBlock';


describe('TitleBlock', () => {
  it('should render div with correct id', () => {
    const wrapper = shallow(<TitleBlock />);
    expect(wrapper.find('#titleBlock').exists()).toBeTruthy();
  });
});
