import React from 'react';
import { shallow } from 'enzyme';

import DimmerViewBlock from '../DimmerViewBlock';


describe('DimmerViewBlock', () => {
  it('should render div with correct id', () => {
    const wrapper = shallow(<DimmerViewBlock />);
    expect(wrapper.find('#dimmerViewBlock').exists()).toBeTruthy();
  });
});
