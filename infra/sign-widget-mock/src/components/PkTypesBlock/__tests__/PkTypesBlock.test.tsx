import React from 'react';
import { shallow } from 'enzyme';

import PkTypesBlock from '../PkTypesBlock';


describe('PkTypesBlock', () => {
  it('should render div with correct id', () => {
    const wrapper = shallow(<PkTypesBlock />);
    expect(wrapper.find('#pkTypesBlock').exists()).toBeTruthy();
  });
});
