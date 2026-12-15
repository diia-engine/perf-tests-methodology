import React from 'react';
import { shallow } from 'enzyme';

import StatusBlock from '../StatusBlock';


describe('StatusBlock', () => {
  it('should render div with correct id', () => {
    const wrapper = shallow(<StatusBlock />);
    expect(wrapper.find('#statusBlock').exists()).toBeTruthy();
  });
});
