import React from 'react';
import { shallow } from 'enzyme';

import PkInfoBlock from '../PkInfoBlock';


describe('PkInfoBlock', () => {
  it('should render div with correct id', () => {
    const wrapper = shallow(<PkInfoBlock onBackClick={() => undefined} />);
    expect(wrapper.find('#pkInfoBlock').exists()).toBeTruthy();
  });
});
