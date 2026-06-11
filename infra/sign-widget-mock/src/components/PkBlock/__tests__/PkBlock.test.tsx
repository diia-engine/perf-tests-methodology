import React from 'react';
import { shallow } from 'enzyme';

import PkBlock from '../PkBlock';


describe('PkBlock', () => {
  it('should render div with correct id', () => {
    const wrapper = shallow(<PkBlock onReadKeyClick={() => undefined} onResetKey={() => undefined} />);
    expect(wrapper.find('#pkBlock').exists()).toBeTruthy();
  });
});
